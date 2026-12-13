package vendor.myhardware.voice;

/**
 * 识别结果回调
 *
 * system_server 执行完语音指令后, 通过此回调返回结果给 vendor 侧
 */
@VintfStability
interface IRecognitionResultCallback {
    void onResult(in String resultText);
    void onError(in String error);
}
