#include "AAudioCapturer.h"
#include <android/log.h>
#include <cstring>
#include <memory>

#define LOG_TAG "AAudioCapturer"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

#define PCM_CARD 0
#define PCM_DEVICE 0
#define PCM_CHANNELS 1
#define PCM_FORMAT PCM_FORMAT_S16_LE

AAudioCapturer::AAudioCapturer()
    : mPcm(nullptr), mRunning(false), mInitialized(false),
      mSampleRate(0), mFramesPerCallback(0), mCallback(nullptr)
{
}

AAudioCapturer::~AAudioCapturer()
{
    mRunning = false;
    if (mInitialized) {
        pthread_join(mCaptureThread, nullptr);
    }
    if (mPcm) {
        pcm_close(mPcm);
        mPcm = nullptr;
    }
}

bool AAudioCapturer::init(int32_t sampleRate, int32_t framesPerCallback, Callback cb)
{
    mSampleRate = sampleRate;
    mFramesPerCallback = framesPerCallback;
    mCallback = cb;

    struct pcm_config config = {
        .channels = PCM_CHANNELS,
        .rate = static_cast<unsigned int>(sampleRate),
        .format = PCM_FORMAT,
        .period_size = static_cast<unsigned int>(framesPerCallback),
        .period_count = 2,
    };

    mPcm = pcm_open(PCM_CARD, PCM_DEVICE, PCM_IN, &config);
    if (!mPcm || !pcm_is_ready(mPcm))
    {
        LOGE("pcm open failed: %s", pcm_get_error(mPcm));
        if (mPcm) {
            pcm_close(mPcm);
            mPcm = nullptr;
        }
        return false;
    }

    LOGI("init success, pcm is ready, period_size=%d", framesPerCallback);

    mRunning = true;
    mInitialized = true;
    pthread_create(&mCaptureThread, nullptr, captureThread, this);
    LOGI("capture thread started");
    return true;
}

void *AAudioCapturer::captureThread(void *arg)
{
    AAudioCapturer *thiz = static_cast<AAudioCapturer *>(arg);
    thiz->captureLoop();
    return nullptr;
}

void AAudioCapturer::captureLoop()
{
    unsigned int period_size = static_cast<unsigned int>(mFramesPerCallback);
    unsigned int frame_size = PCM_CHANNELS * sizeof(int16_t);
    unsigned int read_count = period_size * frame_size;
    std::unique_ptr<int16_t[]> buffer(new int16_t[period_size * PCM_CHANNELS]);

    LOGI("captureLoop started, period_size=%u, read_count=%u", period_size, read_count);

    while (mRunning)
    {
        int ret = pcm_read(mPcm, buffer.get(), read_count);
        if (ret != 0) {
            LOGE("pcm_read failed: %s", pcm_get_error(mPcm));
            continue;
        }

        if (mCallback != nullptr)
        {
            if (!mCallback(buffer.get(), period_size)) {
                break;
            }
        }
    }

    LOGI("captureLoop exited");
}
