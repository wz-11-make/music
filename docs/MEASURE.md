# 实测：指令匹配准确率 与 文本→执行时延

测量对象是**「指令文本 → 动作」**这一层（system_server 里的模糊匹配）+ **回调执行链路**，
不含语音识别质量。

## 1. 文本 → 动作匹配准确率（43 条）

**方法**：`adb shell service call com.myServer.ISystemController/default 1 s16 "<口令>"`
直接调用 `executeCommand(String)`（绕过语音），比对返回的 `action`。

**结果**：**41 / 43 = 95.3%**。

**两个失败**：

| 口令 | 返回 | 原因 |
|---|---|---|
| 给我放首歌 | unknown | 词表只有 `放歌`/`播歌`/`放音乐`，没有 `放首歌`；且 2 字关键词不走模糊匹配（`partialMatch` 直接 0），插一个字就匹配不上 |
| 播放视频 | music_play（应 open_video） | `播放` 命中 music_play 得 0.85（0.7 + 2/4×0.3）；open_video 的关键词是 `打开视频`/`视频页面`/`打开MV`，都不包含 |

**真实语音侧**（23 次识别事件）：4 次正确命中、1 次乱码误匹配（0.51 分命中 `music_next`，阈值 0.5 偏低）、18 次未知。
阈值提到 0.6 可挡住（真实口令都 ≥0.92）。

## 2. 指令文本 → 回调执行时延

**方法**：从 logcat 抓 `Best match` → `onVoiceCommand` → `dispatch result` 三行日志的时间戳做差。

**结果**（23 个样本）：**中位 5 ms，最大 27 ms**。

## 3. 复现脚本

```
python3 tools/test-accuracy.py     # 43 条口令匹配测试
```
