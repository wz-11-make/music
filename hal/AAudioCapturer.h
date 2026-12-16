#ifndef AAUDIO_CAPTURER_H
#define AAUDIO_CAPTURER_H

#include <cstdint>
#include <atomic>
#include <aaudio/AAudio.h>
#include <pthread.h>

// 返回 true 继续采集, 返回 false 停止采集线程
using Callback = bool (*)(int16_t *audioData, int32_t numFrames);

// 采集器 —— 名字里的 AAudio 终于是真的了。
//
// 历史（重要，别再走回去）：
//   最初它用 tinyalsa 直接 open /dev/snd/pcmC0D0c。在 venus(lahaina) 上这条路
//   走不通，必须是官方 Audio HAL 来开流：
//     1) 裸 pcm 要先自己 set 录音路由 "MultiMedia1 Mixer TX_CDC_DMA_TX_3"=1
//        （官方 mixer_paths.xml 的 audio-record 路径），否则
//        pcm_prepare 报 EINVAL + 内核 "ASoC: no backend DAIs enabled"；
//     2) 路由设上之后仍然挂在 DSP 层：
//        afe_apr_send_pkt DSP returned error[ADSP_EBADPARAM] / __afe_port_start failed -22，
//        AFE 端口启动需要 Audio HAL 提供的校准块(cal_block)，我们拿不到。
//   结论：这类设备上必须走官方音频栈（AAudio → audioserver → Audio HAL）。
//
// 之所以现在能这么做：libaaudio 只有 system 变体（无 vendor 变体），
//   所以本二进制从 /vendor/bin 挪到了 /system/bin（见 hal/Android.bp）。
// 录音权限：audioserver 的 checkRecordingInternal 对 uid 1000(system) 直接放行
//   （frameworks/av/media/utils/ServiceUtilities.cpp:159 +
//    isAudioServerOrMediaServerOrSystemServerOrRootUid 里 AID_SYSTEM），
//   所以 rc 里 user system 就够，不需要额外的权限申请。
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

    AAudioStream *mStream;
    std::atomic<bool> mRunning;
    bool mInitialized;

    int32_t mSampleRate;
    int32_t mFramesPerCallback;
    Callback mCallback;
    pthread_t mCaptureThread;
};

#endif
