#ifndef VOICE_HAL_CLIENT_H
#define VOICE_HAL_CLIENT_H

#include <memory>
#include <string>
#include <functional>

#include "aidl/vendor/myhardware/voice/IVoiceRecognitionService.h"
#include "aidl/vendor/myhardware/voice/IRecognitionResultCallback.h"
#include "aidl/vendor/myhardware/voice/BnRecognitionResultCallback.h"

namespace android {

using ::aidl::vendor::myhardware::voice::IVoiceRecognitionService;
using ::aidl::vendor::myhardware::voice::IRecognitionResultCallback;

class VoiceHalClient {
public:
    VoiceHalClient() = default;
    ~VoiceHalClient() = default;

    bool connect();
    void sendRecognitionResult(const std::string& text);

    using ResultCallback = std::function<void(const std::string&)>;
    void setResultCallback(ResultCallback cb);

private:
    std::shared_ptr<IVoiceRecognitionService> mService;
    ResultCallback mResultCallback;
};

} // namespace android

#endif // VOICE_HAL_CLIENT_H
