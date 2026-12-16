#!/usr/bin/env python3
"""从 logcat 提取「语音结束 → 指令执行」的时间链与指令匹配数据。

时间起点怎么定（这是算得准的关键）：
  Vosk 在 VoskSpeechRecognizer::onAudioData 里用「partial 不变」判静默，
  kSilenceFrameTimeout=80 帧 × 10ms/帧 = 800ms。也就是说
      ENDPOINT 日志时间 = 用户真正说完 + 800ms 左右
  日志里 `=== ENDPOINT silence=N ===` 带着 N 帧（不是固定 80，会略大），
  所以   语音结束估计时刻 = ENDPOINT 时间 - N × 10ms
  这个估算误差 ~1 帧(10ms)，比拿 ENDPOINT 当起点更接近「语音结束」。

时间链（每条都在 logcat 里，ms 精度）：
  VoskRecognizer        === ENDPOINT silence=N final={"text":...}     ← Vosk 出最终文本
  VoiceServiceMain      Sending to system_server: <text>              ← native→HAL 调用
  VoiceCommandExecutor  Best match: <action> score=<s>                ← 匹配完成
  VoiceCmdReceiver      >>> onVoiceCommand from system_server: {json}  ← 回调到 App
  VoiceCmdReceiver      <<< dispatch result: {json}                   ← App 执行返回
"""
import csv
import os
import re
import statistics
import subprocess
import sys
from datetime import datetime

TAGS = ["VoskRecognizer", "VoiceServiceMain", "VoiceCommandExecutor",
        "VoiceCmdReceiver", "VoiceRecognitionService", "VoiceCommandDispatcher"]
OUT_CSV = os.path.join(os.path.dirname(__file__), "voice-flow-data.csv")

LINE_RE = re.compile(r"^(\d\d-\d\d) (\d\d:\d\d:\d\d\.\d+) [A-Z]/(\w+)\(\s*\d+\): (.*)$")


def pull_logcat():
    cmd = ["adb", "logcat", "-d", "-v", "time", "-s"] + TAGS
    out = subprocess.run(cmd, capture_output=True, text=True, timeout=120).stdout
    return out.splitlines()


def ts_parse(s):
    today = datetime.now().strftime("%m-%d")
    return datetime.strptime(today + " " + s, "%m-%d %H:%M:%S.%f")


def extract_events(lines):
    """把日志行解析成事件列表。多行 JSON 会合并到其起始事件上。"""
    events = []
    pending = None  # (kind, text) 等待后续 JSON 行

    for raw in lines:
        m = LINE_RE.match(raw)
        if not m:
            continue
        _, t, tag, msg = m.groups()
        try:
            ts = ts_parse(t)
        except Exception:
            continue

        if "=== ENDPOINT" in msg:
            sm = re.search(r"silence=(\d+)", msg)
            events.append({"t": ts, "kind": "endpoint", "silence": int(sm.group(1)) if sm else 0,
                           "text": "", "raw": msg})
            pending = ("endpoint_text", events[-1])
            continue

        if "Sending to system_server:" in msg:
            events.append({"t": ts, "kind": "send", "text": msg.split(":", 1)[1].strip(),
                           "raw": msg})
            pending = ("send_text", events[-1])
            continue

        if msg.startswith("Best match:"):
            mm = re.match(r"Best match: (\S+) score=([\d.]+)", msg)
            events.append({"t": ts, "kind": "match",
                           "action": mm.group(1) if mm else "?",
                           "score": float(mm.group(2)) if mm else 0.0, "raw": msg})
            pending = None
            continue

        if ">>> onVoiceCommand from system_server:" in msg:
            events.append({"t": ts, "kind": "cmdrecv", "json": msg.split(":", 1)[1].strip(),
                           "raw": msg})
            pending = None
            continue

        if "<<< dispatch result:" in msg:
            events.append({"t": ts, "kind": "dispatch",
                           "json": msg.split(":", 1)[1].strip(), "raw": msg})
            pending = None
            continue

        # 多行 JSON 里的 "text" 字段 / 后续片段
        if pending:
            kind, ev = pending
            tm = re.search(r'"text"\s*:\s*"([^"]*)"', msg)
            if tm and kind in ("endpoint_text", "send_text") and not ev.get("text"):
                ev["text"] = tm.group(1)
            if msg.rstrip().endswith("} ===}") or msg.strip() == "} ===":
                pending = None
            continue
    return events


def pair_events(events):
    """把事件按时间顺序配成一次完整的命令流。"""
    rows = []
    i = 0
    n = len(events)
    while i < n:
        ev = events[i]
        if ev["kind"] != "endpoint":
            i += 1
            continue
        ep = ev
        seq = {"endpoint": ep}
        j = i + 1
        # 一次命令流 <= 2 秒内的事件
        while j < n and (events[j]["t"] - ep["t"]).total_seconds() < 2.0:
            e = events[j]
            if e["kind"] == "endpoint":
                break
            seq.setdefault(e["kind"], e)
            j += 1
            # 取到 dispatch 就收工
            if e["kind"] == "dispatch":
                break
        rows.append(seq)
        i = j if j > i else i + 1
    return rows


def summarize(rows):
    out = []
    for seq in rows:
        ep = seq["endpoint"]
        silence_ms = ep.get("silence", 0) * 10
        speech_end = ep["t"].timestamp() - silence_ms / 1000.0
        recv = seq.get("cmdrecv")
        disp = seq.get("dispatch")
        match = seq.get("match")
        send = seq.get("send")

        code = action = score = detail = ""
        if match:
            action = match.get("action", "")
            score = "%.2f" % match.get("score", 0.0)
        if recv:
            mj = re.search(r'"action":"([^"]*)"', recv.get("json", ""))
            if mj: action = mj.group(1)
            mc = re.search(r'"code":(-?\d+)', recv.get("json", ""))
            if mc: code = mc.group(1)
            md = re.search(r'"detail":"([^"]*)"', recv.get("json", ""))
            if md: detail = md.group(1)
        if disp:
            md = re.search(r'"detail":"([^"]*)"', disp.get("json", ""))
            if md: detail = md.group(1)

        row = {
            "endpoint_time": ep["t"].strftime("%m-%d %H:%M:%S.") + f"{ep['t'].microsecond // 1000:03d}",
            "silence_ms": silence_ms,
            "text": ep.get("text", ""),
            "send_ms": round((send["t"] - ep["t"]).total_seconds() * 1000) if send else "",
            "match_ms": round((match["t"] - ep["t"]).total_seconds() * 1000) if match else "",
            "cmdrecv_ms": round((recv["t"] - ep["t"]).total_seconds() * 1000) if recv else "",
            "dispatch_ms": round((disp["t"] - ep["t"]).total_seconds() * 1000) if disp else "",
            "match_action": match.get("action", "") if match else "",
            "score": score,
            "action": action,
            "code": code,
            "detail": detail,
        }
        # 语音结束→执行：= silence_ms(已耗) + (dispatch - endpoint)
        if disp:
            row["speech_end_to_dispatch_ms"] = silence_ms + int(row["dispatch_ms"])
        else:
            row["speech_end_to_dispatch_ms"] = ""
        out.append(row)
    return out


def main():
    lines = pull_logcat()
    events = extract_events(lines)
    rows = summarize(pair_events(events))
    if not rows:
        print("没有解析到 ENDPOINT 事件（确认已开启音量、已解锁、Vosk 在跑）")
        return 1

    cols = ["endpoint_time", "text", "silence_ms", "send_ms", "match_ms", "cmdrecv_ms",
            "dispatch_ms", "speech_end_to_dispatch_ms", "match_action", "score", "action",
            "code", "detail"]
    with open(OUT_CSV, "w", newline="") as f:
        w = csv.DictWriter(f, fieldnames=cols)
        w.writeheader()
        for r in rows:
            w.writerow(r)

    print(f"{'端点时刻':<22} {'识别文本':<14} {'静默ms':>6} {'send':>5} {'match':>6} {'recv':>5} {'disp':>5} "
          f"{'语音结束→执行ms':>15} {'匹配action':<16} {'score':>5}")
    for r in rows:
        print(f"{r['endpoint_time']:<22} {r['text']:<14} {r['silence_ms']:>6} "
              f"{str(r['send_ms']):>5} {str(r['match_ms']):>6} {str(r['cmdrecv_ms']):>5} "
              f"{str(r['dispatch_ms']):>5} {str(r['speech_end_to_dispatch_ms']):>15} "
              f"{r['match_action']:<16} {r['score']:>5}")

    e2d = [int(r["dispatch_ms"]) for r in rows if r["dispatch_ms"] != ""]
    total = [int(r["speech_end_to_dispatch_ms"]) for r in rows if r["speech_end_to_dispatch_ms"] != ""]
    matched = [r for r in rows if r["action"] and r["action"] != "unknown"]
    print()
    print(f"共 {len(rows)} 次端点事件；其中 {len(matched)} 次匹配到有效指令")
    if e2d:
        print(f"ENDPOINT(出文本) → App执行: 中位数 {statistics.median(e2d):.0f} ms "
              f"(min {min(e2d)}, max {max(e2d)})")
    if total:
        print(f"语音结束(估算) → App执行: 中位数 {statistics.median(total):.0f} ms "
              f"(min {min(total)}, max {max(total)})")
        print("  其中 ~800ms 是 Vosk 的静默端点判定（kSilenceFrameTimeout=80帧×10ms），"
              "属设计值，不是延迟缺陷。")
    print(f"明细已写入 {OUT_CSV}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
