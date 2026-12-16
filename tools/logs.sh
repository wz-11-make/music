#!/bin/bash
# logs.sh —— 看语音链路日志的常用命令封装
#
# 为什么需要这个脚本：
#   这台设备的音频驱动每秒刷几十行（msm_pcm_soft_volume_ctl_get / cs35l41 ...），
#   logcat 默认 256KiB 缓冲会在几十秒内被冲掉，把语音链路的日志挤没。
#   → 所以第一步永远是 logcat -G 16M 调大缓冲（shell 权限就够）。
#
# 链路各段的 tag：
#   AAudioCapturer        采集（AAudio → audioserver → Audio HAL；16k/160帧）
#                         ★ 历史：曾用 tinyalsa 裸开 pcmC0D0c，在 lahaina 上走不通，
#                           已改 AAudio（详见 PITFALLS.md 第 12 节）
#   VoiceServiceMain      native 服务主循环（Sending to system_server）
#   VoiceHalClient        vendor 侧 binder 客户端
#   VoiceRecognitionService   system_server 侧 HAL 服务（发布、回调）
#   VoiceCommandExecutor  system_server 侧匹配器（打分/action）
#   VoiceCmdReceiver      App 侧回调接收与执行
#   VoiceCommandDispatcher App 执行动作
set -u
TAGS="AAudioCapturer VoskRecognizer VoiceServiceMain VoiceHalClient VoiceRecognitionService VoiceCommandExecutor VoiceCmdReceiver VoiceCommandDispatcher"

case "${1:-default}" in
  big)
    adb logcat -G 16M; adb logcat -g | head -5 ;;
  live)
    adb logcat -c
    adb logcat -v threadtime -s $TAGS ;;
  tail)
    adb logcat -d -t 300 -v threadtime -s $TAGS | tail -40 ;;
  all)
    adb logcat -d -v threadtime -s $TAGS | tail -100 ;;
  crash)
    adb logcat -d -b crash | tail -60 ;;
  kernel)
    adb logcat -d -b kernel -t 200 | tail -40 ;;
  send)
    # 绕过麦克风，直接测"文本→action"：service call ... 1 s16 "<文本>"
    adb shell service call com.myServer.ISystemController/default 1 s16 "${2:-播放音乐}" ;;
  flow)
    # 只看流程里程碑：从采集 → 识别 → 匹配 → 执行
    # 用 -t 让 lag 小，实时跟随；Ctrl-C 退出
    adb logcat -c
    adb logcat -v time -s VoskRecognizer VoiceServiceMain VoiceCommandExecutor VoiceCmdReceiver VoiceRecognitionService 2>/dev/null \
      | grep --line-buffered -E "voice detected|ENDPOINT|Sending to system_server|Best match|onVoiceCommand|dispatch result|callback registered|Services published|init ok|failure|failed|Exception" ;;
  state)
    echo "--- 服务 ---"; adb shell service list | grep -E "myServer|myhardware"
    echo "--- 进程 ---"; adb shell 'pidof native_voice_service; pidof com.android.systemmusic'
    echo "--- 属性 ---"; adb shell 'getprop sys.boot_completed; getprop ro.adb.secure; getprop ro.debuggable'
    echo "--- 前台/方向 ---"; adb shell 'dumpsys window | grep mFocusedApp | head -1; dumpsys window displays | grep mCurrentRotation | head -1' ;;
  *)
    sed -n '2,20p' "$0" ;;
esac
