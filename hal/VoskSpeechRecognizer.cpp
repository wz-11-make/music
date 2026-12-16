#include "VoskSpeechRecognizer.h"
#include "AAudioCapturer.h"

#include <vosk_api.h>
#include <android/log.h>
#include <cstring>

#undef LOG_TAG
#define LOG_TAG "VoskRecognizer"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

VoskSpeechRecognizer* VoskSpeechRecognizer::sInstance = nullptr;

VoskSpeechRecognizer::VoskSpeechRecognizer()
    : mModel(nullptr), mRecognizer(nullptr),
      mCanSend(false), mLastSendTime(std::chrono::steady_clock::now()),
      mSilenceFrames(0), mHasResult(false) {
    mModelPath = "/vendor/etc/vosk-model-small-cn";
    sInstance = this;
}

VoskSpeechRecognizer::~VoskSpeechRecognizer() {
    sInstance = nullptr;
    mAudioCapturer.reset();
    if (mRecognizer) vosk_recognizer_free(mRecognizer);
    if (mModel) vosk_model_free(mModel);
}

bool VoskSpeechRecognizer::init() {
    mModel = vosk_model_new(mModelPath.c_str());
    if (!mModel) {
        LOGE("Vosk model load failed: %s", mModelPath.c_str());
        return false;
    }
    mRecognizer = vosk_recognizer_new(mModel, 16000.0f);
    if (!mRecognizer) {
        LOGE("Vosk recognizer create failed");
        return false;
    }

    vosk_recognizer_set_nlsml(mRecognizer, 2);
    LOGI("init ok, nlsml=2");

    mAudioCapturer = std::make_unique<AAudioCapturer>();
    // 16kHz / 160 帧 = 10ms 一帧；Vosk small-cn 模型要求 16k 输入，
    // 静默判定 kSilenceFrameTimeout=80 帧就是按这个帧长算的 800ms
    if (!mAudioCapturer->init(16000, 160, audioDataCallback)) {
        LOGE("AudioCapturer init failed");
        return false;
    }
    return true;
}

void VoskSpeechRecognizer::allowNextResult() {
    mCanSend = true;
    LOGI("allowNextResult");
}

bool VoskSpeechRecognizer::hasResult() const {
    std::lock_guard<std::mutex> lock(mResultMutex);
    return mHasResult;
}

std::string VoskSpeechRecognizer::takeResult() {
    std::lock_guard<std::mutex> lock(mResultMutex);
    mHasResult = false;
    return std::move(mPendingResult);
}

void VoskSpeechRecognizer::waitForResult(int timeoutMs) {
    std::unique_lock<std::mutex> lock(mResultMutex);
    if (timeoutMs > 0) {
        mResultCv.wait_for(lock, std::chrono::milliseconds(timeoutMs),
                           [this] { return mHasResult; });
    } else {
        mResultCv.wait(lock, [this] { return mHasResult; });
    }
}

bool VoskSpeechRecognizer::audioDataCallback(int16_t* data, int32_t numFrames) {
    if (sInstance) {
        return sInstance->onAudioData(data, numFrames);
    }
    return true;
}

bool VoskSpeechRecognizer::hasVoskContent(const char* json) {
    if (json == nullptr) return false;
    if (strstr(json, "\"text\": \"\"") != nullptr) return false;
    if (strstr(json, "\"text\" : \"\"") != nullptr) return false;
    if (strstr(json, "\"partial\": \"\"") != nullptr) return false;
    if (strstr(json, "\"partial\" : \"\"") != nullptr) return false;
    return true;
}

// ─── 音频回调线程: 不间断喂 PCM + 人声/噪声区分 + 静默超时收割 ──

bool VoskSpeechRecognizer::onAudioData(const int16_t* data, int32_t numFrames) {
    if (!mRecognizer) return true;

    // ① 不间断喂 PCM 给 Vosk
    int voskStatus = vosk_recognizer_accept_waveform(
        mRecognizer, (const char*)data, numFrames * sizeof(int16_t));

    // ② 用 Vosk partial 判断是否还在说话
    //    partial 不变 = 人停了, 内容还在涨 = 仍在说话
    const char* partial = vosk_recognizer_partial_result(mRecognizer);
    bool hasContent = hasVoskContent(partial);

    if (hasContent) {
        if (mBestPartial.empty()) {
            LOGI(">>> voice detected: %s", partial);
        }

        if (strcmp(partial, mBestPartial.c_str()) != 0) {
            // partial 内容变了 → 人还在说
            mBestPartial = partial;
            mSilenceFrames = 0;
        } else {
            // partial 内容没变 → 可能说完了
            mSilenceFrames++;
        }
    } else {
        // 完全没内容
        mSilenceFrames = 0;
    }

    // ③ 静默超时 → 收割结果 (由 Vosk final_result 产出最终文本)
    if (!mBestPartial.empty() && mSilenceFrames > kSilenceFrameTimeout) {
        const char* finalJson = vosk_recognizer_final_result(mRecognizer);

        LOGI("=== ENDPOINT silence=%d final=%s cached=%s ===",
             mSilenceFrames,
             finalJson ? finalJson : "null",
             mBestPartial.c_str());

        const char* text = nullptr;
        if (hasVoskContent(finalJson)) {
            text = finalJson;
        } else {
            text = mBestPartial.c_str();
        }

        std::string result(text);
        mBestPartial.clear();
        mSilenceFrames = 0;

        // ④ 回调超时检测 + 发送 (mCanSend 门控, 等 system_server 回调后才允许下一个)
        if (!mCanSend.load()) {
            auto elapsed = std::chrono::steady_clock::now() - mLastSendTime;
            if (elapsed > std::chrono::milliseconds(kCallbackTimeoutMs)) {
                LOGI("!!! callback timeout %lldms", elapsed.count());
                mCanSend = true;
            }
        }

        if (mCanSend.exchange(false)) {
            mLastSendTime = std::chrono::steady_clock::now();
            {
                std::lock_guard<std::mutex> lock(mResultMutex);
                mPendingResult = std::move(result);
                mHasResult = true;
                LOGI(">>> STORED: %s", mPendingResult.c_str());
            }
            mResultCv.notify_one();
        } else {
            LOGI("!!! DISCARDED: %s", result.c_str());
        }
    }

    // 每秒状态日志
    static int sFrameCount = 0;
    if (++sFrameCount % 100 == 0) {
        LOGI("[STAT] frame=%d vosk=%d silence=%d partial=%s",
             sFrameCount, voskStatus, mSilenceFrames,
             partial ? partial : "null");
    }

    return true;
}
