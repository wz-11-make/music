# 语音指令链路：时延与准确率实测

测试时间：2026-12-15 13:00–15:00
设备：Xiaomi 11 (venus)，LineageOS 23.2 自编译，`system_server` 自带 `VoiceRecognitionManagerService`
复现脚本：`measure-voice.sh`、`test-accuracy.py`、`callcmd.py`

---

## 一、链路怎么分段（这是做分层测量的依据）

```
[麦克风] → AAudio 16kHz/160帧(10ms)
   → Vosk 流式识别 → 判定静默（kSilenceFrameTimeout=80帧×10ms = 800ms）
   → final_result 出文本
   → VoiceHalClient → system_server (ISystemController.../IVoiceRecognition 服务)
   → VoiceCommandExecutor 模糊匹配出 action JSON
   → 回调 App（IVoiceCommandCallback）→ App 执行动作
```

分段：

| 段 | 内容 | 能否自动测 |
|---|---|---|
| A | 说话结束 → 出文本 | ❌ 需要真人/音频注入 |
| B | 文本 → action JSON | ✅ 可直接 `service call` 打进去 |
| C | system_server → App 回调 → 执行 | ⚠️ 需 App 侧触发 |

**做法**：`ISystemController.executeCommand(String)` 是同步方法，直接通过
`adb shell service call ... 1 s16 "<文本>"` 调用，返回值就是匹配结果 JSON。
这样 B 段就能脱离麦克风自动化测量（脚本 `callcmd.py` 负责解码 Parcel 里的 UTF-16 串）。

---

## 二、时延

### B 段：文本 → action JSON（实测）

43 条指令，每次调用计时（含 adb 往返）：

```
中位数 24 ms，最小 18 ms，最大 29 ms
```

**注意**：这个数含约 15–20ms 的 `adb shell` 往返开销，是 B 段的**上界**。
`VoiceCommandExecutor` 本身是纯内存字符串匹配（关键词 `contains` + 滑动窗口编辑距离，
43 条 CommandDef，每条几组关键词），进程内耗时可忽略（<1ms 量级）。

### A 段：说话结束 → 出文本（设计值，未实测）

- **静默判定**：`VoskSpeechRecognizer` 中 `kSilenceFrameTimeout = 80` 帧，
  每帧 10ms（AAudio 配置 16000Hz / 160 帧）→ **800ms 固定等待**。
  这是"说完话后还要等 0.8 秒才反应"的来源，也是整条链路的最大单项。
- **Vosk 解码**：`final_result` 在静默触发后执行，典型 50–200ms（依赖语句长度和设备算力）；
  **此项未实测**（需要真人说话或音频注入）。

### 合计

```
≈ 800ms（静默判定，设计值） + 50~200ms（Vosk 解码，未实测）
  + <1ms（B 段进程内匹配） + App 执行耗时
≈ 0.9 ~ 1.1 秒   （估算，A 段为设计值 + 经验值，非实测）
```

想缩短这个数，唯一有效的杠杆是 **降低 `kSilenceFrameTimeout`**（比如 40 帧 = 400ms），
代价是更容易在停顿处截断句子。这是一次纯参数取舍，不是 bug。

---

## 三、准确率（匹配层）

43 条口令（含填充词、同义词、应为 unknown 的干扰项），期望 action 取自
`VoiceCommandExecutor.java` 的关键词表：

```
通过 41 / 43 = 95.3%
```

### 2 个真实缺陷

| 输入 | 期望 | 实际 | 原因 |
|---|---|---|---|
| `给我放首歌` | music_play | **unknown** | 关键词表只有 `放歌`/`播歌`/`放音乐`，没有 `放首歌`；而 `放歌` 是 2 字词，`partialMatch` 对 ≤2 字的词直接 `return 0`（只走精确 `contains`），所以子串插字完全匹配不到 |
| `播放视频` | open_video | **music_play** | `播放` 命中 music_play（0.7 + 2/4×0.3 = 0.85）；open_video 的关键词只有 `打开视频`/`视频页面`/`打开MV`，`播放视频` 不含其中任何一个，模糊匹配分数更低 |

### 一个被我纠正的误判

`把音量调到最大` 原本被我写进"应当 unknown"，实测返回
`{"action":"volume_set","detail":"100"}` —— `extractParam` 里有
`.replace("最大","100")`，是**正确行为**，是我期望值写错了。已修正测试。

### 说明

- 这 95.3% 是**文本→动作**的匹配准确率，**不含 ASR 识别错误**。
  Vosk small-cn 的识别错误率取决于口音/环境噪音，本次未测（需要音频注入）。
- 要修上面两条，改 `VoiceCommandExecutor` 的关键词表即可（加 `放首歌`；给 open_video 补
  `播放视频`/`视频`，或把 `视频` 提到高优先级），属于一次小改动 + 重编 services.jar。

---

## 四、桌面 & 开机启动 & 横屏（已验证）

| 项 | 做法 | 验证 |
|---|---|---|
| 默认桌面 | APK 清单加 `MAIN`+`HOME`+`DEFAULT` intent-filter（apktool 改 + platform 重签），再 `cmd package set-home-activity --user 0 com.android.systemmusic/.MainActivity` | `cmd package resolve-activity -a MAIN -c HOME` → 返回本应用 |
| 开机自启 | 作为 HOME 由系统在启动时拉起，不需要额外开机广播 | **重启后实测**：开机约 60s 后 `mFocusedApp=com.android.systemmusic/.MainActivity`（之前短暂显示 `FallbackHome`，属正常过渡） |
| 始终横屏 | 两个 Activity 的 `screenOrientation="landscape"`（APK 内已有）；系统侧 `ignoreOrientationRequest=false`，targetSdk=34 不受 Android 16 大屏方向限制影响 | `dumpsys window displays` → `mCurrentRotation=ROTATION_90`，`cur=3200x1440` |

---

## 五、当前设备状态（2026-12-15 15:00）

- `sys.boot_completed=1`，`ro.adb.secure=0`，`ro.debuggable=1`（adb 免授权，可 root 需开设置项）
- binder 服务已发布：`vendor.myhardware.voice.IVoiceRecognitionService/default`（编号 277）、
  `com.myServer.ISystemController/default`（编号 76）
- `native_voice_service` 运行中（RSS 正常，稳定 1 小时+，不重启 → Vosk 模型 init 成功）
- App 作为默认桌面运行，横屏
- 未验证：**完整声学链路**（真人说话 → 文字 → 动作）。需要音频注入或人工测试。

---

## 六、实测：语音结束 → 指令执行 的时间链（2026-12-15 21:24–22:06）

脚本：`measure-flow.py`（从 logcat 解析），明细：`voice-flow-data.csv`。

**起点怎么算**：Vosk 在 `onAudioData` 里用「partial 不变」判静默，
`kSilenceFrameTimeout=80` 帧 × 10ms。日志 `=== ENDPOINT silence=N ===` 带着帧数，
所以 `语音结束估算时刻 = ENDPOINT 时间 - N×10ms`（实测 N 恒为 81 帧 = 810ms）。

**23 次端点事件实测**（毫秒，相对 ENDPOINT 时刻）：

| 识别文本 | 静默 | send | match | recv | dispatch | 语音结束→执行 | 匹配 | score |
|---|---|---|---|---|---|---|---|---|
| 播放 音乐 | 810 | 0 | 6 | 7 | 8 | **818** | music_play | 0.92 |
| 下 一首 | 810 | 1 | 4 | 5 | 6 | **816** | music_next | 1.00 |
| 暂停 | 810 | 1 | 3 | 3 | 5 | **815** | music_pause | 1.00 |
| 播放 音乐 | 810 | 0 | 3 | 4 | 4 | **814** | music_play | 0.92 |
| 但 看看 我 的 不 想 这么 好 的 处理 | 810 | 0 | 24 | 24 | 27 | **837** | music_next | 0.51 ← 误匹配 |
| 其余 18 条（`分`/`饭`/`呢`/`对`/`这里`/`污染`/`分析`/`陈女士 说`…） | 810 | 0–1 | 2–20 | 2–21 | 2–21 | 812–831 | null(unknown) | 0.00 |

### 结论

```
ENDPOINT(出文本) → App执行   中位数 5 ms   （min 2 / max 27）
语音结束(估算)   → App执行   中位数 815 ms （min 812 / max 837）
```

**这 815ms 里 ~810ms 全是 Vosk 的静默端点判定**（`kSilenceFrameTimeout=80` 帧×10ms），
是设计值；`send/match/recv/dispatch` 四段加起来只有 2–27ms。
要压缩总时延，唯一杠杆是调小 `kSilenceFrameTimeout`（比如 40 帧→400ms），
代价是句子中间稍一停顿就会被切断。

### 指令匹配数据（真实语音）

23 次端点里 5 次匹配到指令，**4 次正确 + 1 次误匹配**：

| 文本 | 匹配 | score | 判定 |
|---|---|---|---|
| 播放 音乐 | music_play | 0.92 | ✓ |
| 下 一首 | music_next | 1.00 | ✓ |
| 暂停 | music_pause | 1.00 | ✓ |
| 播放 音乐 | music_play | 0.92 | ✓ |
| **但 看看 我 的 不 想 这么 好 的 处理** | music_next | **0.51** | ✗ 噪声误匹配 |

**误匹配原因**：`MIN_CONFIDENCE = 0.5` 太低。这条乱码是环境噪声被 Vosk 识别成文字，
`keywordScore` 的 `partialMatch`（滑动窗口编辑距离）给 `下一首` 类关键词打到 0.51 就过了阈值。
真实口令的分数都在 0.92 以上 ⇒ **把阈值提到 0.6 就能挡掉这类误匹配**，且不影响真实口令。

### 离线准确率（文本→action，`test-accuracy.py`，43 条）

```
通过 41 / 43 = 95.3%
单次调用耗时中位数 34 ms（含 adb 往返 15–20ms，进程内 <1ms）
```
两个已知缺陷（见第四节）：`给我放首歌`→unknown（缺 `放首歌` 关键词）、
`播放视频`→music_play（应 open_video）。
