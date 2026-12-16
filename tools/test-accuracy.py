#!/usr/bin/env python3
"""语音指令匹配准确率 + 时延测试。

链路分层（这是分层测量的依据）：
  A. 声学：说话结束 → Vosk 判定静默（kSilenceFrameTimeout=80帧×10ms = 800ms，设计值）
     → final_result 解码（典型 50–200ms）
  B. 文本 → 动作：ISystemController.executeCommand(text) 内部
     StaticCommand 模糊匹配 + 生成 JSON，同步返回
  C. App 执行：system_server 回调 App 的 IVoiceCommandCallback → App 执行动作

本脚本测 B（以及 C 的耗时下限）。A 段需要真人/音频注入，无法自动化。
B 的实测值包含 adb 往返（约 15–20ms 固定开销），因此它是 B 的**上界**。
"""
import json, statistics, sys, time
sys.path.insert(0, "/home/wangzhi/lineage/deliverables/music")
from callcmd import call

# (语音文本, 期望 action)；期望值取自 VoiceCommandExecutor.java 的 CommandDef 关键词表
CASES = [
    # 基础音乐
    ("播放音乐", "music_play"), ("暂停", "music_pause"), ("下一首", "music_next"),
    ("上一首", "music_prev"), ("停止播放", "music_stop"), ("打开收音机", "music_radio"),
    # 带填充词（FILLER_WORDS: 帮我/请/我要/我想/来/一下/...）
    ("帮我播放音乐", "music_play"), ("请暂停", "music_pause"),
    ("我想听下一首", "music_next"), ("给我放首歌", "music_play"),
    ("麻烦关掉音乐", "music_stop"),
    # 音量
    ("声音大点", "volume_up"), ("小声点", "volume_down"), ("静音", "volume_mute"),
    ("取消静音", "volume_unmute"), ("音量调到80", "volume_set"),
    ("音量多少", "volume_status"), ("音量", "volume_set"),
    # 亮度
    ("亮一点", "brightness_up"), ("暗一点", "brightness_down"),
    ("亮度调到50", "brightness_set"), ("自动亮度", "brightness_auto"),
    ("亮度多少", "brightness_status"), ("亮度", "brightness_set"),
    # 无线
    ("打开WIFI", "wifi_on"), ("关WIFI", "wifi_off"),
    ("打开蓝牙", "bluetooth_on"), ("关闭蓝牙", "bluetooth_off"),
    # 系统
    ("截图", "screenshot"), ("锁屏", "sleep"), ("重启", "reboot"), ("关机", "shutdown"),
    # 查询
    ("电量多少", "battery"), ("几点了", "time"),
    ("现在在放什么", "music_status"),
    # 导航
    ("打开音乐", "open_music"), ("打开设置", "open_settings"), ("打开视频", "open_video"),
    # 干扰项 / 应判 unknown
    ("今天天气怎么样", "unknown"), ("讲个笑话", "unknown"), ("你好", "unknown"),
    ("播放视频", "open_video"),          # 含"播放"，但有"视频" → 更容易误判成 music_play
    ("把音量调到最大", "volume_set"),      # extractParam 把"最大"归一成 100（实测 detail="100"）
]

rows, lat = [], []
for text, expect in CASES:
    js, dt, raw = call(text)
    action = None
    try:
        action = json.loads(js)["action"] if js else None
    except Exception:
        action = None
    ok = (action == expect)
    rows.append((text, expect, action, ok))
    lat.append(dt * 1000)

n = len(rows); p = sum(1 for r in rows if r[3])
print(f"{'输入':<20} {'期望':<18} {'实际':<18} 结果")
for t, e, a, ok in rows:
    print(f"{t:<20} {e:<18} {str(a):<18} {'PASS' if ok else 'FAIL'}")
print()
print(f"准确率: {p}/{n} = {p*100/n:.1f}%")
print(f"单次调用耗时(含 adb 往返): 中位数 {statistics.median(lat):.0f} ms, "
      f"最小 {min(lat):.0f} ms, 最大 {max(lat):.0f} ms")
print("注: 该耗时是 B 段(匹配+JSON)的上界，固定含约 15-20ms adb 往返。")
