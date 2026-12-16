#!/usr/bin/env python3
"""调用 system_server 的 ISystemController.executeCommand 并解码返回值。

为什么用 service call 而不是从 App 里触发：
  语音链路 = 麦克风 → Vosk(ASR) → HAL → system_server 匹配 → 回调 App 执行。
  "匹配 → 执行"这一段可以直接用 service call 打进去，不需要真人对麦克风说话，
  因此可以自动化地测**匹配准确率**和**这一段链路的时延**。
  （ASR 那一段需要真人/音频注入，不在这个脚本范围内。）

service call 的输出是 Parcel 的十六进制 dump，字符串按 UTF-16LE 存放：
  第 1 个 word 是 status(0)，第 2 个是字符数，之后是 UTF-16 码元。
"""
import re, subprocess, sys, time

SVC = "com.myServer.ISystemController/default"

def call(text: str, timeout=15):
    t0 = time.time()
    out = subprocess.run(["adb","shell","service","call",SVC,"1","s16",text],
                         capture_output=True, text=True, timeout=timeout).stdout
    dt = time.time() - t0
    # 提取所有 8 位十六进制 word
    words = re.findall(r"\b([0-9a-f]{8})\b", out)
    if len(words) < 3:
        return None, dt, out
    n = int(words[1], 16)
    if n > 4096: n = 4096
    chars = []
    for w in words[2:2+n]:
        v = int(w, 16)
        chars.append(chr(v & 0xFFFF))
        hi = (v >> 16) & 0xFFFF
        if hi: chars.append(chr(hi))
    return "".join(chars).strip("\x00"), dt, out

if __name__ == "__main__":
    txt = sys.argv[1] if len(sys.argv) > 1 else "播放音乐"
    js, dt, raw = call(txt)
    print(f"输入: {txt}")
    print(f"耗时: {dt*1000:.0f} ms (含 adb 往返)")
    print(f"返回: {js}")
