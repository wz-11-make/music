#ifndef VOSK_RECOGNIZER_H
#define VOSK_RECOGNIZER_H

#include <string>
#include <memory>
#include <atomic>
#include <mutex>
#include <condition_variable>
#include <chrono>
#include <vosk_api.h>

class AAudioCapturer;

class VoskSpeechRecognizer {
public:
    VoskSpeechRecognizer();
    ~VoskSpeechRecognizer();

    bool init();

    void allowNextResult();

    bool hasResult() const;
    std::string takeResult();
    void waitForResult(int timeoutMs = 0);

private:
    static constexpr int kSilenceFrameTimeout = 80;   // 800ms 静默超时
    static constexpr int kCallbackTimeoutMs = 2000;

    static bool audioDataCallback(int16_t* data, int32_t numFrames);
    bool onAudioData(const int16_t* data, int32_t numFrames);

    static bool hasVoskContent(const char* json);

    std::string mModelPath;
    VoskModel* mModel;
    VoskRecognizer* mRecognizer;
    std::unique_ptr<AAudioCapturer> mAudioCapturer;

    std::atomic<bool> mCanSend;
    std::chrono::steady_clock::time_point mLastSendTime;

    std::string mBestPartial;   // 语音期间缓存 partial, 静默后不再更新
    int mSilenceFrames;          // 连续静默帧数

    mutable std::mutex mResultMutex;
    mutable std::condition_variable mResultCv;
    std::string mPendingResult;
    bool mHasResult;

    static VoskSpeechRecognizer* sInstance;
};

#endif
