#!/bin/bash
# diag-boot.sh —— 设备一旦 adb 可用，立刻把所有关键证据抓下来
#
# 为什么写成脚本：反复"卡在 boot animation 却看不到日志"的成本太高。
# 擦机后 adb 授权需要 system_server 正常才能弹窗，而 system_server 崩了就没日志 ——
# 死循环。构建里加了 ro.adb.secure=0 打破它，这个脚本负责一次抓全。
set -u
OUT=~/lineage/deliverables/music/diag-$(date +%H%M%S)
mkdir -p "$OUT"
echo "输出目录: $OUT"

g() { adb shell "$1" 2>&1 | tr -d '\r'; }

echo "== 0. 连接 =="
adb devices
[ "$(adb devices | awk 'NR>1{print $2; exit}')" = "device" ] || { echo "!! adb 不是 device 状态"; exit 1; }

echo "== 1. 基本状态 =="
{
  echo "boot_completed=$(g 'getprop sys.boot_completed')"
  echo "bootanim=$(g 'getprop init.svc.bootanim')"
  echo "zygote=$(g 'getprop init.svc.zygote')"
  echo "system_server_pid=$(g 'pidof system_server')"
  echo "incremental=$(g 'getprop ro.build.version.incremental')"
  echo "slot=$(g 'getprop ro.boot.slot_suffix')"
  echo "adb_secure=$(g 'getprop ro.adb.secure')"
} | tee "$OUT/state.txt"

echo "== 2. 我们的服务 =="
{
  echo "svc=$(g 'getprop init.svc.native_voice_service')"
  echo "pid=$(g 'pidof native_voice_service')"
} | tee "$OUT/native_voice.txt"

echo "== 3. system_server 崩溃栈（最重要）=="
adb logcat -d -b crash 2>/dev/null > "$OUT/crash.log"
grep -m1 -A25 "FATAL EXCEPTION IN SYSTEM PROCESS" "$OUT/crash.log" | head -30 | tee "$OUT/system_server_fatal.txt"
if [ ! -s "$OUT/system_server_fatal.txt" ]; then echo "   （crash buffer 里没有 system_server 崩溃）" | tee -a "$OUT/system_server_fatal.txt"; fi

echo "== 4. 我们的组件日志 =="
adb logcat -d -s VoiceServiceMain VoskRecognizer VoiceHalClient VoiceRecognitionService VoiceCmdReceiver 2>/dev/null > "$OUT/ours.log"
tail -20 "$OUT/ours.log"

echo "== 5. linker / 缺库 =="
adb logcat -d 2>/dev/null | grep -iE "native_voice|libvosk|CANNOT LINK" | tail -15 | tee "$OUT/linker.txt"

echo "== 6. avc denied（SELinux）=="
g 'dmesg' 2>/dev/null | grep -i avc | tail -30 > "$OUT/avc.txt"
adb logcat -d -b events 2>/dev/null | grep -i "avc:" | tail -30 >> "$OUT/avc.txt"
grep -icE "native_voice|voice_controller|hal_voice" "$OUT/avc.txt" | xargs -I{} echo "  与我们相关的 avc 条数: {}"

echo "== 7. binder 服务是否发布 =="
g 'service list' 2>/dev/null | grep -E "myServer|myhardware.voice" | tee "$OUT/binder_services.txt"

echo "== 8. APK 与权限 =="
{
  g 'ls -lZ /system/priv-app/SystemMusic/SystemMusic.apk'
  g 'dumpsys package com.android.systemmusic' | grep -E "versionName|targetSdk|granted=true|DEVICE_POWER|REBOOT|READ_FRAME_BUFFER" | head -12
} | tee "$OUT/apk.txt"

echo "== 9. 音频通路 =="
{
  g 'ls -l /dev/snd/ | grep -E "pcmC0D0c|controlC0"'
  g 'dumpsys media.audio_flinger' | grep -iE "Input|VA_CDC|record" | head -10
} | tee "$OUT/audio.txt"

echo
echo "== 汇总 =="
echo "崩溃栈: $OUT/system_server_fatal.txt"
echo "全部:   $OUT/"
