#!/bin/bash
# verify-music.sh —— 刷机后验证 SystemMusic2 语音链路是否真的在跑
#
# 为什么这么验（每条都对应一个"看起来成功其实没发生"的坑）：
# 1) 刷机的 OKAY 不能信 —— 要比对镜像里文件的 size/mtime 与本地产物
# 2) 服务"启动了"不等于"连上了" —— HAL 客户端的 fromBinder 可能静默失败，
#    表现是 vendor 进程活着但永远在 retry
# 3) logcat 里的 init ok 才是 Vosk 模型真正加载成功的证据
#    (VoskSpeechRecognizer.cpp 的 init 成功路径会打 "init ok, nlsml=2")
# 4) App 的"已注册回调"是链路最后一环，缺了它 system_server 收到文本也执行不了
#
# 用法: ./verify-music.sh    (设备需已 adb 连接)
set -u
PASS=0; FAIL=0; UNK=0
ok()   { echo "  [PASS] $1"; PASS=$((PASS+1)); }
bad()  { echo "  [FAIL] $1"; FAIL=$((FAIL+1)); }
unk()  { echo "  [UNVERIFIABLE] $1"; UNK=$((UNK+1)); }

ADB="adb"
echo "== 0. 设备 =="
$ADB devices | grep -qw device || { echo "!! 没有设备"; exit 1; }
echo "  $(adb shell getprop ro.build.version.release) / SDK $(adb shell getprop ro.build.version.sdk)"

echo
echo "== 1. 文件是否真的进了分区 =="
LOCAL_VENDOR=~/lineage/source/out/target/product/venus
for f in vendor/bin/native_voice_service vendor/lib64/libvosk.so; do
    lsz=$(stat -c%s "$LOCAL_VENDOR/$f" 2>/dev/null)
    dsz=$(adb shell stat -c%s "/$f" 2>/dev/null | tr -d '\r')
    if [ -n "$dsz" ] && [ "$lsz" = "$dsz" ]; then
        ok "/$f size=$dsz 与产物一致"
    else
        bad "/$f 本地=$lsz 设备=$dsz"
    fi
done

nmodel=$(adb shell "ls /vendor/etc/vosk-model-small-cn 2>/dev/null | wc -l" | tr -d '\r')
if [ "${nmodel:-0}" -ge 10 ]; then ok "Vosk 模型目录存在，$nmodel 个条目"
else bad "Vosk 模型目录异常 (条目数=${nmodel:-0})"; fi

apk=$(adb shell "ls /system/priv-app/SystemMusic/SystemMusic.apk 2>/dev/null" | tr -d '\r')
if [ -n "$apk" ]; then ok "APK 已预置: $apk"; else bad "APK 未预置"; fi

echo
echo "== 2. init 是否把 vendor 服务拉起来了 =="
svc=$(adb shell getprop init.svc.native_voice_service | tr -d '\r')
echo "  init.svc.native_voice_service = ${svc:-<empty>}"
case "$svc" in
    running) ok "vendor 服务在跑" ;;
    stopped|"") bad "vendor 服务没跑（看 logcat -s VoiceServiceMain）" ;;
    *) unk "服务状态=$svc" ;;
esac
pid=$(adb shell pidof native_voice_service | tr -d '\r')
[ -n "$pid" ] && ok "pid=$pid" || unk "拿不到 pid"

echo
echo "== 3. Vosk 模型是否加载成功 =="
initline=$(adb logcat -d -s VoskRecognizer 2>/dev/null | grep -c "init ok")
if [ "${initline:-0}" -ge 1 ]; then
    ok "看到 'init ok'（模型加载 + 识别器创建成功）"
else
    bad "没有 'init ok' —— 模型或音频通路有问题"
fi
adb logcat -d -s VoskRecognizer 2>/dev/null | tail -5 | sed 's/^/    /'

echo
echo "== 4. HAL 是否真的连通 =="
conn=$(adb logcat -d -s VoiceHalClient 2>/dev/null | grep -c "Connected to system_server HAL service")
retry=$(adb logcat -d -s VoiceHalClient 2>/dev/null | grep -c "fromBinder failed")
if [ "${conn:-0}" -ge 1 ]; then ok "vendor → system_server 已连通"
else bad "没连通"; fi
[ "${retry:-0}" -ge 1 ] && bad "出现过 $retry 次 'fromBinder failed'（接口 hash/版本不匹配的典型症状）"

echo
echo "== 5. system_server 是否发布了两个 binder 服务 =="
for s in vendor.myhardware.voice.IVoiceRecognitionService/default com.myServer.ISystemController/default; do
    if adb shell "service list" 2>/dev/null | grep -q "$s"; then ok "已发布 $s"
    else bad "未发布 $s"; fi
done

echo
echo "== 6. App 权限与回调注册 =="
granted=$(adb shell dumpsys package com.android.systemmusic 2>/dev/null | grep -E "DEVICE_POWER|REBOOT|READ_FRAME_BUFFER|WRITE_SETTINGS" | head -6)
if [ -n "$granted" ]; then
    echo "  签名级权限:"; echo "$granted" | sed 's/^/    /'
    if echo "$granted" | grep -q "granted=true"; then ok "签名级权限已授予"
    else unk "权限列表里有但没看到 granted=true（装好后需首次 launch 触发）"; fi
else
    unk "读不到权限状态"
fi
reg=$(adb logcat -d -s VoiceCmdReceiver 2>/dev/null | grep -c "CONNECTED: callback registered")
if [ "${reg:-0}" -ge 1 ]; then ok "App 已注册回调（链路完整）"
else unk "App 未注册回调 —— 需要先打开一次 App"; fi

echo
echo "== 7. 最近一次识别流程（如果说过话）=="
adb logcat -d -s VoiceRecognitionService 2>/dev/null | tail -8 | sed 's/^/    /'

echo
echo "=============================================="
echo "PASS=$PASS  FAIL=$FAIL  UNVERIFIABLE=$UNK"
[ "$FAIL" -eq 0 ] || exit 1
