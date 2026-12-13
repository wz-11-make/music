package vendor.myhardware.voice;

import vendor.myhardware.voice.IRecognitionResultCallback;

/**
 * 语音识别 Stable AIDL HAL 接口
 *
 * vendor 侧语音识别进程通过此接口将识别结果发送到 system_server
 * system_server 实现此接口并注册到 ServiceManager
 */
@VintfStability
interface IVoiceRecognitionService {
    /**
     * 发送语音识别文本到 system_server
     * system_server 处理完后通过 callback 返回执行结果
     */
    void onRecognitionResult(in String text, in IRecognitionResultCallback callback);
}
