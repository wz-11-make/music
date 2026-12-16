# SystemMusic2 —— Android 系统级离线语音控制服务

在一台 **Xiaomi 11 (venus) / LineageOS 23.2 (Android 16)** 上，从零实现的
**离线语音控制**系统：说一句「播放音乐」「下一首」「把音量调到 80」，设备立刻执行——
全程不联网，语音识别在本机完成。

不是「一个 App 调系统 API」，而是一条**贯穿 Android 四层的完整链路**：
native 守护进程 → Stable AIDL HAL → `system_server` 系统服务 → 平台签名 priv-app。

---

## 架构

```
 麦克风
   │  AAudio (16kHz / mono / 160 帧 = 10ms)
   ▼
┌─────────────────────────────────────────────┐
│ /system/bin/native_voice_service  (C++ 守护进程, 域 native_voice)
│   ├─ AAudioCapturer      采集（走 audioserver → 官方 Audio HAL）
│   ├─ VoskSpeechRecognizer Vosk 中文小模型流式识别 + 静默端点检测
│   └─ VoiceHalClient      Stable AIDL 客户端
└───────────────┬─────────────────────────────┘
                │  Binder（AIDL HAL，@VintfStability，已在框架 VINTF manifest 声明）
                ▼
┌─────────────────────────────────────────────┐
│ system_server  (Java SystemService)
│   VoiceRecognitionManagerService
│     ├─ IVoiceRecognitionService  接收识别文本
│     ├─ VoiceCommandExecutor      文本 → 模糊匹配 → action JSON
│     └─ ISystemController         回调已注册的 App
└───────────────┬─────────────────────────────┘
                │  Binder 回调
                ▼
┌─────────────────────────────────────────────┐
│ /system/priv-app/SystemMusic/  (平台签名 priv-app，默认桌面，强制横屏)
│   VoiceCommandReceiverService  →  VoiceCommandDispatcher
│   真正执行：播放/暂停/切歌、音量、亮度、截图、WiFi/蓝牙/开关机
└─────────────────────────────────────────────┘
```

职责边界（读源码确认，不是推测）：

| 组件 | 负责 | 不负责 |
|---|---|---|
| `native_voice_service` | 采集、Vosk 识别、把文本送进 system_server | 不做指令匹配 |
| `VoiceRecognitionManagerService` | 文本 → action JSON、广播给 App | **不执行任何动作** |
| `SystemMusic` | 执行动作 | 不做识别 |

---

## 实测数据

| 指标 | 数值 |
|---|---|
| 识别文本 → 回调执行（匹配 + 回调链路） | **中位 5 ms**，最大 27 ms |
| 语音结束 → 指令执行（含 Vosk 800ms 静默端点判定） | **中位 815 ms** |
| 文本 → 动作匹配准确率（43 条测试口令） | **95.3%**（41/43） |
| 真实语音测试（23 次端点事件） | 4 次正确命中，1 次噪声误匹配，18 次未知 |
| 音频流 | 160000 帧 / 10s = 16kHz，稳定无丢帧 |

> 815ms 里约 800ms 是 `kSilenceFrameTimeout = 80 帧 × 10ms` 的端点静默判定，
> 属设计取舍，不是延迟缺陷。见 [`docs/MEASURE.md`](docs/MEASURE.md)。

完整测量方法、脚本与原始数据见 [`docs/MEASURE.md`](docs/MEASURE.md)。

---

## 目录结构

```
aidl/             AIDL HAL 接口 vendor.myhardware.voice（已冻结 v1，含 aidl_api）
hal/              C++ 守护进程：AAudioCapturer / VoskSpeechRecognizer /
                  VoiceHalClient / main.cpp / bootlog.c / init rc / Android.bp
prebuilt/         libvosk（AAR 0.3.75 arm64）+ Vosk 中文小模型 vosk-model-small-cn
system_service/   system_server 侧 Java 服务 + ISystemController AIDL
app/              SystemMusic.apk（平台签名，已加 HOME 过滤）
                  + privapp-permissions-systemmusic.xml
music.mk          集成到 AOSP：PRODUCT_PACKAGES / PRODUCT_COPY_FILES
sepolicy/         SELinux 策略（native_voice_service.te + 上下文片段）
patches/          对 AOSP 的 6 个补丁（见下）
SystemMusic2/     音乐视频 App 的 Kotlin 源码（Gradle 工程）
docs/             踩坑记录 PITFALLS / 实测 MEASURE / 部署 DEPLOY
tools/            刷机、日志、测量脚本
```

## 集成到 AOSP

把它放进源码树：

```bash
cp -r <repo> vendor/music
```

然后打上 `patches/` 里的补丁（每个都能 `git apply`）：

| 补丁 | 内容 |
|---|---|
| `0001-frameworks-base-voice-service.patch` | `SystemServer` 里启动 `VoiceRecognitionManagerService` |
| `0002-system-libhidl-vintf-manifest.patch` | 框架 VINTF manifest 声明 AIDL HAL |
| `0003-system-sepolicy-voice.patch` | plat 侧 SELinux 策略（域、service_contexts、file_contexts） |
| `0004-vendor-lineage-adb-insecure.patch` | 开发版关闭 adb 授权校验 |
| `0005-device-xiaomi-venus.patch` | `inherit vendor/music/music.mk` + 调试属性 |
| `0006-device-xiaomi-sm8350-common.patch` | 构建相关 |

再让 device 继承 `vendor/music/music.mk`：

```makefile
$(call inherit-product-if-exists, vendor/music/music.mk)
```

之后 `m systemimage`。

## 刷机

设备是 A/B + 动态分区，`system` 是 `super` 里的逻辑分区，**必须在 fastbootd 里刷**：

```bash
adb reboot fastboot
fastboot getvar is-userspace          # 必须是 yes
fastboot flash system out/target/product/venus/system.img
fastboot flash vendor <注入后的 vendor.img>   # vendor 用官方镜像 + 注入（见下）
fastboot reboot
```

**vendor 分区只能用官方闭源镜像**，我们的东西是通过
[`tools/repack-vendor.sh`](tools/repack-vendor.sh) 注入进去的（ext4 重打包，
保留全部 xattr/权限/inode，只加模型和调试属性）。不要 `m vendorimage`。

## 验证

```bash
tools/logs.sh state                 # 服务/进程/解锁状态/前台/方向
tools/logs.sh flow                  # 实时看完整语音链路
python3 tools/measure-flow.py       # 从 logcat 统计时延+匹配数据
python3 tools/test-accuracy.py      # 43 条口令的离线准确率
```

## 已知限制

- **重启后需要滑屏解锁**：设备处于 Direct Boot 锁定态时（`dumpsys user` 显示
  `RUNNING_LOCKED`）只有 direct-boot-aware 组件可解析，App 不是默认桌面会看起来
  「没起来」。解锁后约 1 分钟 App 自动作为桌面启动。
- **噪声误匹配**：`MIN_CONFIDENCE = 0.5` 偏低，环境噪声被识别成乱码时有 0.51 分
  命中 `music_next` 的情况。提到 0.6 可拦住（真实口令都在 0.92+）。
- 两个已知匹配缺陷：`给我放首歌` → unknown；`播放视频` → music_play（应 open_video）。
- **必须在 `/system/bin`**：`libaaudio` 没有 vendor 变体，所以守护进程不能放
  `/vendor/bin`；`vendor` 里只留 Vosk 模型。

## 文档

- [`docs/PITFALLS.md`](docs/PITFALLS.md) —— **13 节踩坑记录**，每条带现象/判据/修法：
  动态分区、xattr 标签、inode 耗尽、privapp 白名单崩 system_server、VINTF 声明、
  SELinux neverallow、Direct Boot、Audio HAL 校准等
- [`docs/MEASURE.md`](docs/MEASURE.md) —— 时延与准确率实测报告
- [`docs/DEPLOY.md`](docs/DEPLOY.md) —— 最初的部署记录（vendor 侧 tinyalsa 方案，已过时，
  但早期构建/刷机经验仍有效）
