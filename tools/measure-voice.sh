#!/bin/bash
# measure-voice.sh —— 测语音指令的时延与匹配准确率
#
# 为什么这么测：
#   1) "说完话→出文本"这一段是设计决定的：VoskSpeechRecognizer 里
#      kSilenceFrameTimeout=80 帧 × 10ms = 800ms 静默判定，改它就是改体验，
#      所以这一段按声明值记录，不实测（实测需要真人说话，无法自动化）。
#   2) "出文本→执行完"这一段完全可以在设备上精确测：直接调 system_server 里
#      的 ISystemController.executeCommand(String)，用 logcat threadtime 时间戳
#      算两个日志点之差。这段是没有声学歧义的纯链路耗时。
#   3) 准确率同理：给匹配层喂固定口令集，比对返回的 action 字段。
#      注意这只测"文本→动作"的匹配准确率，不含 ASR 识别错误。
#
# 用法: ./measure-voice.sh
set -u
SVC=com.myServer.ISystemController/default

say() { printf '%-22s' "$1"; }
adb get-state >/dev/null 2>&1 || { echo "!! 无设备"; exit 1; }

echo "== 0. 前置检查 =="
if ! adb shell service list 2>/dev/null | grep -q "$SVC"; then
    echo "!! $SVC 未发布（system_server 里的语音服务没起来）"
    exit 1
fi
echo "   $SVC 已发布"

# AIDL: ISystemController { String executeCommand(String); void registerCallback(...); }
# 事务号按声明顺序：1 = executeCommand
call_exec() {
    adb shell service call "$SVC" 1 s16 "$1" 2>/dev/null
}

echo
echo "== 1. 匹配准确率（口令 → action）=="
printf "%-4s %-28s %-16s %-16s %s\n" "#" "输入" "期望action" "实际action" "结果"
i=0; pass=0; fail=0; failed_list=""
while IFS='|' read -r phrase expect; do
    [ -z "$phrase" ] && continue
    i=$((i+1))
    out=$(call_exec "$phrase")
    # service call 输出形如: Result: Parcel(\n   0x00000000: 00000000 0000000f 0075006a ... '...json...')
    # 直接从中抽 action
    act=$(echo "$out" | grep -o '"action":"[^"]*"' | head -1 | cut -d'"' -f4)
    [ -z "$act" ] && act=$(echo "$out" | tr -d '\n' | sed -n 's/.*"action":\s*"\([^"]*\)".*/\1/p')
    [ -z "$act" ] && act="(解析失败)"
    if [ "$act" = "$expect" ]; then
        res="PASS"; pass=$((pass+1))
    else
        res="FAIL"; fail=$((fail+1)); failed_list="$failed_list$phrase(期望$expect 实际$act)\n"
    fi
    printf "%-4s %-28s %-16s %-16s %s\n" "$i" "$phrase" "$expect" "$act" "$res"
done <<'CASES'
播放音乐|music_play
暂停|music_pause
下一首|music_next
上一首|music_prev
停止播放|music_stop
音量调到80|volume_set
声音大点|volume_up
小声点|volume_down
静音|volume_mute
亮度调到50|brightness_set
屏幕亮点|brightness_up
打开WIFI|wifi_on
关WIFI|wifi_off
开蓝牙|bluetooth_on
截图|screenshot
几点了|time
电量多少|battery
现在在放什么|music_status
音量多少|volume_status
重启|reboot
打开设置|open_settings
CASES

echo
echo "== 2. 链路时延（出文本 → 执行完）=="
echo "   做法：连续调用 executeCommand，从 logcat 抓 VoiceRecognitionService 的"
echo "   'Voice text from vendor' 与 'Result:' 两个日志点的时间差。"
echo "   （service call 路径不经过 Vosk，所以这里测的是纯匹配耗时）"
adb logcat -c 2>/dev/null
for n in 1 2 3 4 5; do call_exec "播放音乐" >/dev/null 2>&1; sleep 0.4; done
sleep 1
delta=$(adb logcat -d -v threadtime -s VoiceRecognitionService 2>/dev/null | grep -E "Voice text from vendor|Result:" | tail -10)
echo "$delta" | sed 's/^/     /'
echo
echo "   注：executeCommand 是同步调用，返回值即执行结果；"
echo "       上面日志用于交叉验证匹配层耗时量级。"

echo
echo "== 3. 声学段（设计值，非实测）=="
echo "   说话结束 → 判定静默: kSilenceFrameTimeout 80 帧 × 10ms = 800 ms"
echo "   静默后 Vosk final_result 解码: 视语句长度，典型 50–200 ms"
echo "   ⇒ 完整链路 ≈ 800ms(端点) + 解码 + 匹配(上面测的) + App执行"

echo
echo "=============================================="
echo "匹配准确率: $pass / $((pass+fail)) = $(awk -v a=$pass -v b=$((pass+fail)) 'BEGIN{printf "%.1f%%", (b>0? a*100/b:0)}')"
[ -n "$failed_list" ] && { echo "失败项:"; printf "$failed_list" | sed 's/^/    /'; }
