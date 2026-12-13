#ifndef AAUDIO_CAPTURER_H
#define AAUDIO_CAPTURER_H

#include <cstdint>
#include <atomic>
#include <tinyalsa/asoundlib.h>
#include <pthread.h>

// 返回 true 继续采集, 返回 false 停止采集线程
using Callback = bool (*)(int16_t *audioData, int32_t numFrames);

class AAudioCapturer
{
public:
    AAudioCapturer();
    ~AAudioCapturer();

    // 初始化并启动采集线程, 整个生命周期只调一次
    bool init(int32_t sampleRate, int32_t framesPerCallback, Callback cb);

private:
    static void *captureThread(void *arg);
    void captureLoop();

    struct pcm *mPcm;
    std::atomic<bool> mRunning;
    bool mInitialized;

    int32_t mSampleRate;
    int32_t mFramesPerCallback;
    Callback mCallback;
    pthread_t mCaptureThread;
};

#endif
