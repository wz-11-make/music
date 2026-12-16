#include "AAudioCapturer.h"
#include <android/log.h>
#include <cstring>
#include <memory>
#include <unistd.h>
#include <time.h>

#define LOG_TAG "AAudioCapturer"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

AAudioCapturer::AAudioCapturer()
    : mStream(nullptr), mRunning(false), mInitialized(false),
      mSampleRate(0), mFramesPerCallback(0), mCallback(nullptr)
{
}

AAudioCapturer::~AAudioCapturer()
{
    mRunning = false;
    if (mInitialized) {
        pthread_join(mCaptureThread, nullptr);
    }
    if (mStream) {
        AAudioStream_close(mStream);
        mStream = nullptr;
    }
}

bool AAudioCapturer::init(int32_t sampleRate, int32_t framesPerCallback, Callback cb)
{
    mSampleRate = sampleRate;
    mFramesPerCallback = framesPerCallback;
    mCallback = cb;

    AAudioStreamBuilder *builder = nullptr;
    aaudio_result_t r = AAudio_createStreamBuilder(&builder);
    if (r != AAUDIO_OK || builder == nullptr) {
        LOGE("AAudioStreamBuilder_create failed: %s", AAudio_convertResultToText(r));
        return false;
    }

    AAudioStreamBuilder_setDirection(builder, AAUDIO_DIRECTION_INPUT);
    AAudioStreamBuilder_setSampleRate(builder, sampleRate);
    AAudioStreamBuilder_setChannelCount(builder, 1);
    AAudioStreamBuilder_setFormat(builder, AAUDIO_FORMAT_PCM_I16);
    // VOICE_RECOGNITION: 走语音识别预设（会启用前端的 AEC/NS 处理，对 ASR 更友好）
    AAudioStreamBuilder_setInputPreset(builder, AAUDIO_INPUT_PRESET_VOICE_RECOGNITION);
    AAudioStreamBuilder_setSharingMode(builder, AAUDIO_SHARING_MODE_SHARED);
    AAudioStreamBuilder_setPerformanceMode(builder, AAUDIO_PERFORMANCE_MODE_NONE);
    AAudioStreamBuilder_setBufferCapacityInFrames(builder, framesPerCallback * 8);

    AAudioStream *stream = nullptr;
    r = AAudioStreamBuilder_openStream(builder, &stream);
    AAudioStreamBuilder_delete(builder);
    if (r != AAUDIO_OK || stream == nullptr) {
        LOGE("AAudioStreamBuilder_openStream failed: %s (%d)",
             AAudio_convertResultToText(r), (int)r);
        return false;
    }

    mStream = stream;

    // 必须显式 start。AAudio 的 openStream 只建立流，不启动；
    // 不调 requestStart 的话 AAudioStream_read 会一直返回 0（超时），
    // 表现就是「captureLoop started」之后再无声息、音频数据不动。
    r = AAudioStream_requestStart(stream);
    if (r != AAUDIO_OK) {
        LOGE("AAudioStream_requestStart failed: %s (%d)",
             AAudio_convertResultToText(r), (int)r);
        AAudioStream_close(stream);
        mStream = nullptr;
        return false;
    }

    LOGI("init success: sampleRate=%d channels=%d format=%d burst=%d framesPerBurst=%d",
         AAudioStream_getSampleRate(stream),
         AAudioStream_getChannelCount(stream),
         (int)AAudioStream_getFormat(stream),
         AAudioStream_getBufferSizeInFrames(stream),
         AAudioStream_getFramesPerBurst(stream));
    LOGI("actual frame size = %d bytes", AAudioStream_getFramesPerBurst(stream));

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
    const int32_t frames = mFramesPerCallback;
    std::unique_ptr<int16_t[]> buffer(new int16_t[frames]);

    LOGI("captureLoop started, frames=%d", frames);

    int errCount = 0;
    long long framesTotal = 0;
    long long lastLogNs = 0;
    struct timespec tsNow;
    while (mRunning) {
        clock_gettime(CLOCK_MONOTONIC, &tsNow);
        const long long now = (long long)tsNow.tv_sec * 1000000000LL + tsNow.tv_nsec;
        int32_t got = AAudioStream_read(mStream, buffer.get(), frames,
                                        1000000000LL /* 1s timeout */);
        if (got < 0) {
            errCount++;
            if (errCount <= 3 || (errCount % 50) == 0) {
                LOGE("AAudioStream_read failed (#%d): %s (%d)",
                     errCount, AAudio_convertResultToText(got), (int)got);
            }
            usleep(200 * 1000);
            continue;
        }
        if (got == 0) continue;

        if (errCount > 0) {
            LOGI("AAudioStream_read recovered after %d errors", errCount);
            errCount = 0;
        }

        // 每 10 秒打一条：证明音频数据真的在流动（AAudioStream_read 返回帧数）。
        // 光看 "captureLoop started" 不能证明有数据 —— read 可能一直超时返回 0。
        framesTotal += got;
        if (now - lastLogNs > 10 * 1000000000LL) {
            LOGI("audio flowing: %lld frames in last %.1fs (%d Hz)",
                 framesTotal, (now - lastLogNs) / 1e9, mSampleRate);
            framesTotal = 0;
            lastLogNs = now;
        }

        if (mCallback != nullptr) {
            if (!mCallback(buffer.get(), got)) {
                break;
            }
        }
    }

    LOGI("captureLoop exited");
}
