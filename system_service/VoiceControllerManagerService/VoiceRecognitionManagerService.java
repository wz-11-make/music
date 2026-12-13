package com.android.server.voice;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.speech.tts.TextToSpeech;
import android.util.Slog;

import com.android.server.SystemService;
import com.myServer.ISystemController;
import com.myServer.IVoiceCommandCallback;

import vendor.myhardware.voice.IVoiceRecognitionService;
import vendor.myhardware.voice.IRecognitionResultCallback;

import java.util.Locale;

/**
 * 语音识别管理服务 —— 运行在 system_server 内
 *
 * 双 Binder 服务:
 *   1. IVoiceRecognitionService  → vendor HAL 调用 onRecognitionResult()
 *   2. ISystemController         → App 注册回调 registerCallback()
 */
public class VoiceRecognitionManagerService extends IVoiceRecognitionService.Stub {

    private static final String TAG = "VoiceRecognitionService";
    private static final String HAL_SERVICE_NAME =
            "vendor.myhardware.voice.IVoiceRecognitionService/default";
    private static final String CONTROLLER_SERVICE_NAME =
            "com.myServer.ISystemController/default";

    private final Context mContext;
    private final HandlerThread mHandlerThread;
    private final Handler mHandler;
    private final VoiceCommandExecutor mExecutor;
    private TextToSpeech mTts;
    private boolean mTtsReady = false;

    // ★ App 回调列表 —— system_server 主动推送识别结果
    private final RemoteCallbackList<IVoiceCommandCallback> mCallbacks =
            new RemoteCallbackList<>();

    // ★ ISystemController Binder（组合，不继承）
    private final ISystemController.Stub mControllerStub = new ISystemController.Stub() {
        @Override
        public String executeCommand(String jsonCommand) {
            return mExecutor.execute(jsonCommand);
        }

        @Override
        public void registerCallback(IVoiceCommandCallback callback) {
            mCallbacks.register(callback);
            try {
                callback.asBinder().linkToDeath(() -> {
                    mCallbacks.unregister(callback);
                }, 0);
            } catch (RemoteException ignored) {}
            Slog.i(TAG, "App callback registered, count="
                    + mCallbacks.getRegisteredCallbackCount());
        }
    };

    // ================================================================
    // Lifecycle
    // ================================================================

    public static final class Lifecycle extends SystemService {

        private final VoiceRecognitionManagerService mService;

        public Lifecycle(Context context) {
            super(context);
            mService = new VoiceRecognitionManagerService(context);
        }

        @Override
        public void onStart() {}

        @Override
        public void onBootPhase(int phase) {
            if (phase == PHASE_ACTIVITY_MANAGER_READY) {
                publishBinderService(HAL_SERVICE_NAME, mService);
                publishBinderService(CONTROLLER_SERVICE_NAME, mService.mControllerStub);
                Slog.i(TAG, "Services published");
                mService.systemReady();
            }
        }

        public void onCleanupUser(int userHandle) {
            mService.onCleanupUser(userHandle);
        }
    }

    // ================================================================
    // 构造
    // ================================================================

    private VoiceRecognitionManagerService(Context context) {
        mContext = context;
        mHandlerThread = new HandlerThread("VoiceServiceWorker");
        mHandlerThread.start();
        mHandler = new Handler(mHandlerThread.getLooper());
        mExecutor = new VoiceCommandExecutor(context);
        initTts();
    }

    // ================================================================
    // TTS
    // ================================================================

    private void initTts() {
        mTts = new TextToSpeech(mContext, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int result = mTts.setLanguage(Locale.CHINESE);
                if (result == TextToSpeech.LANG_MISSING_DATA ||
                    result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Slog.w(TAG, "TTS Chinese not supported");
                } else {
                    mTtsReady = true;
                    Slog.i(TAG, "TTS initialized");
                }
            } else {
                Slog.e(TAG, "TTS init failed: " + status);
            }
        });
    }

    private void speakAsync(String text) {
        if (!mTtsReady || mTts == null) return;
        mHandler.post(() -> mTts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "voice_feedback"));
    }

    // ================================================================
    // 生命周期
    // ================================================================

    private void systemReady() {
        Slog.i(TAG, "systemReady");
    }

    private void onCleanupUser(int userHandle) {
        Slog.i(TAG, "onCleanupUser: " + userHandle);
    }

    public void shutdown() {
        Slog.i(TAG, "shutdown");
        if (mTts != null) {
            mTts.shutdown();
            mTts = null;
        }
        mHandlerThread.quitSafely();
    }

    // ================================================================
    // AIDL VINTF 稳定性
    // ================================================================

    @Override
    public int getInterfaceVersion() { return 1; }

    @Override
    public String getInterfaceHash() { return ""; }

    // ================================================================
    // HAL 接口 —— vendor 侧调用
    // ================================================================

    @Override
    public void onRecognitionResult(String text, IRecognitionResultCallback callback) {
        Slog.i(TAG, "Voice text from vendor: " + text);

        String voiceText = text;
        try {
            org.json.JSONObject json = new org.json.JSONObject(text);
            voiceText = json.optString("text", text);
        } catch (Exception e) {}

        String cleaned = voiceText.replaceAll("\\s+", "");
        Slog.i(TAG, "Cleaned text: " + cleaned);

        if (cleaned.isEmpty()) {
            try {
                callback.onResult("{\"code\":-1,\"action\":\"empty\",\"detail\":\"empty text\"}");
            } catch (Exception e) {
                Slog.e(TAG, "Callback failed", e);
            }
            return;
        }

        mHandler.post(() -> {
            String result;
            try {
                result = mExecutor.execute(cleaned);
            } catch (Exception e) {
                Slog.e(TAG, "execute failed", e);
                result = "{\"code\":-2,\"action\":\"error\",\"detail\":\"" + e.getMessage() + "\"}";
            }
            Slog.i(TAG, "Result: " + result);

            // TTS 反馈
            String feedback = mExecutor.extractFeedbackText(result);
            if (feedback != null && !feedback.isEmpty()) {
                speakAsync(feedback);
            }

            // ★ 通知所有已注册的 App 回调
            notifyAppCallbacks(result);

            try {
                callback.onResult(result);
            } catch (Exception e) {
                Slog.e(TAG, "Callback failed", e);
            }
        });
    }

    // ★ 广播识别结果给所有已注册的 App 回调
    private void notifyAppCallbacks(String jsonResult) {
        int count = mCallbacks.beginBroadcast();
        for (int i = 0; i < count; i++) {
            try {
                mCallbacks.getBroadcastItem(i).onVoiceCommand(jsonResult);
            } catch (RemoteException e) {
                Slog.w(TAG, "App callback dead");
            }
        }
        mCallbacks.finishBroadcast();
    }
}
