#include "VoiceHalClient.h"

#include <android/log.h>
#include <android/binder_manager.h>
#include <chrono>
#include <thread>

#undef LOG_TAG
#define LOG_TAG "VoiceHalClient"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

using namespace aidl::vendor::myhardware::voice;
using namespace ::ndk;

namespace android {

static const char* HAL_SERVICE_NAME = "vendor.myhardware.voice.IVoiceRecognitionService/default";

bool VoiceHalClient::connect() {
    while (true) {
        AIBinder* raw = AServiceManager_waitForService(HAL_SERVICE_NAME);
        if (!raw) {
            LOGE("Waiting for system_server HAL service, retry...");
            std::this_thread::sleep_for(std::chrono::milliseconds(1000));
            continue;
        }

        SpAIBinder binder(raw);
        mService = IVoiceRecognitionService::fromBinder(binder);
        if (!mService) {
            LOGE("fromBinder failed, retry...");
            std::this_thread::sleep_for(std::chrono::milliseconds(1000));
            continue;
        }

        LOGI("Connected to system_server HAL service");
        return true;
    }
}

void VoiceHalClient::setResultCallback(ResultCallback cb) {
    mResultCallback = std::move(cb);
}

void VoiceHalClient::sendRecognitionResult(const std::string& text) {
    if (!mService) {
        LOGE("Service not connected");
        return;
    }

    class Callback : public BnRecognitionResultCallback {
    public:
        Callback(ResultCallback cb) : mCb(std::move(cb)) {}
        ::ndk::ScopedAStatus onResult(const std::string& resultText) override {
            LOGI("Result from system_server: %s", resultText.c_str());
            if (mCb) mCb(resultText);
            return ScopedAStatus::ok();
        }
        ::ndk::ScopedAStatus onError(const std::string& error) override {
            LOGE("Error from system_server: %s", error.c_str());
            return ScopedAStatus::ok();
        }
    private:
        ResultCallback mCb;
    };

    auto callback = SharedRefBase::make<Callback>(mResultCallback);
    auto status = mService->onRecognitionResult(text, callback);
    if (!status.isOk()) {
        LOGE("onRecognitionResult failed: %s", status.getDescription().c_str());
    }
}

} // namespace android
