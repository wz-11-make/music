#include <android/log.h>
#include <android/binder_process.h>
#include <memory>
#include <string>

#include "VoskSpeechRecognizer.h"
#include "VoiceHalClient.h"

#undef LOG_TAG
#define LOG_TAG "VoiceServiceMain"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

class VoiceLoop {
public:
    bool init() {
        if (!mHalClient.connect()) {
            LOGE("Connect to HAL service failed");
            return false;
        }

        mHalClient.setResultCallback([this](const std::string& result) {
            LOGI("Callback from system_server: %s", result.c_str());
            mRecognizer->allowNextResult();
            LOGI("Ready for next recognition");
        });

        mRecognizer = std::make_unique<VoskSpeechRecognizer>();
        if (!mRecognizer->init()) {
            LOGE("Recognizer init failed");
            return false;
        }

        mRecognizer->allowNextResult();
        LOGI("Voice loop initialized, listening...");
        return true;
    }

    void run() {
        while (true) {
            mRecognizer->waitForResult();
            if (mRecognizer->hasResult()) {
                std::string text = mRecognizer->takeResult();
                LOGI("Sending to system_server: %s", text.c_str());
                mHalClient.sendRecognitionResult(text);
            }
        }
    }

private:
    std::unique_ptr<VoskSpeechRecognizer> mRecognizer;
    android::VoiceHalClient mHalClient;
};

int main() {
    LOGI("Voice Service starting (vendor, AIDL HAL)...");

    ABinderProcess_startThreadPool();

    VoiceLoop loop;
    if (!loop.init()) {
        LOGE("Init failed");
        return -1;
    }

    loop.run();
    return 0;
}
