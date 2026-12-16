# SystemMusic2 —— Android 系统级离线语音控制服务

在 **Xiaomi 11 (venus) / LineageOS 23.2 (Android 16)** 上实现的一套
**离线语音控制**系统：说一句「播放音乐」「下一首」「把音量调到 80」，设备立刻执行。

不是一个 App 调系统 API，而是一条**贯穿 Android 四层**的完整链路：
native 守护进程 → Stable AIDL HAL → `system_server` 系统服务 → 平台签名 priv-app。

---

## 架构

```
             语音指令（本机离线识别）
                   │
                   ▼
┌─────────────────────────────────────────────┐
│ /system/bin/native_voice_service  (C++ 守护进程, 域 native_voice)
│   ├─ 本地离线识别（流式）
│   └─ VoiceHalClient      Stable AIDL 客户端
└───────────────┬─────────────────────────────┘
                │  Binder（AIDL HAL，@VintfStability，已在框架 VINTF manifest 声明）
                ▼
┌─────────────────────────────────────────────┐
│ system_server  (Java SystemService)
│   VoiceRecognitionManagerService
│     ├─ IVoiceRecognitionService  接收文本
│     ├─ VoiceCommandExecutor      文本 → 模糊匹配 → action JSON
│     └─ ISystemController         回调已注册的 App
└───────────────┬─────────────────────────────┘
                │  Binder 回调
                ▼
┌─────────────────────────────────────────────┐
│ /system/priv-app/SystemMusic/  (平台签名 priv-app，默认桌面，强制横屏)
│   VoiceCommandReceiverService  →  VoiceCommandDispatcher
│   执行：播放/暂停/切歌、音量、亮度、截图、WiFi/蓝牙/开关机
└─────────────────────────────────────────────┘
```

职责边界：

| 组件 | 负责 | 不负责 |
|---|---|---|
| `native_voice_service` | 本地离线识别、把文本送进 system_server | 不做指令匹配 |
| `VoiceRecognitionManagerService` | 文本 → action JSON、广播给 App | **不执行任何动作** |
| `SystemMusic` | 执行动作 | 不做识别 |

---

## 实测数据

| 指标 | 数值 |
|---|---|
| 指令文本 → 回调执行（匹配 + 回调链路） | **中位 5 ms**，最大 27 ms |
| 文本 → 动作匹配准确率（43 条测试口令） | **95.3%**（41/43） |
| 真实语音测试（23 次识别事件） | 4 次正确命中，1 次误匹配，18 次未知 |

完整方法、脚本与原始数据见 [`docs/MEASURE.md`](docs/MEASURE.md)。

---

## 目录结构

```
aidl/             AIDL HAL 接口 vendor.myhardware.voice（已冻结 v1，含 aidl_api）
hal/              C++ 守护进程（本地离线识别 + AIDL 客户端）+ init rc + Android.bp
prebuilt/         离线识别用的库与中文模型
system_service/   system_server 侧 Java 服务 + ISystemController AIDL
app/              SystemMusic.apk（平台签名，已加 HOME 过滤）
                  + privapp-permissions-systemmusic.xml
music.mk          集成到 AOSP：PRODUCT_PACKAGES / PRODUCT_COPY_FILES
sepolicy/         SELinux 策略（native_voice_service.te + 上下文片段）
patches/          对 AOSP 的 6 个补丁（见下）
SystemMusic2/     音乐视频 App 的 Kotlin 源码（Gradle 工程）
docs/             踩坑记录 PITFALLS / 实测 MEASURE
tools/            日志、测量脚本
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
| `0004-vendor-lineage-adb-insecure.patch` | 开发版属性配置（ro.adb.secure / ro.debuggable） |
| `0005-device-xiaomi-venus.patch` | `inherit vendor/music/music.mk` + 调试属性 |
| `0006-device-xiaomi-sm8350-common.patch` | 构建相关 |

再让 device 继承 `vendor/music/music.mk`：

```makefile
$(call inherit-product-if-exists, vendor/music/music.mk)
```

之后 `m systemimage`。

## 验证

```bash
tools/logs.sh state                 # 服务/进程/解锁状态/前台/方向
python3 tools/test-accuracy.py      # 43 条口令的文本→动作匹配准确率
```

## 已知限制

- **重启后需要滑屏解锁**：设备处于 Direct Boot 锁定态时（`dumpsys user` 显示
  `RUNNING_LOCKED`）只有 direct-boot-aware 组件可解析，App 不是默认桌面会看起来
  「没起来」。解锁后约 1 分钟 App 自动作为桌面启动。
- **噪声误匹配**：`MIN_CONFIDENCE = 0.5` 偏低，环境噪声被识别成乱码时有 0.51 分
  命中 `music_next` 的情况。提到 0.6 可拦住（真实口令都在 0.92+）。
- 两个已知匹配缺陷：`给我放首歌` → unknown；`播放视频` → music_play（应 open_video）。

## 文档

- [`docs/PITFALLS.md`](docs/PITFALLS.md) —— 踩坑记录，每条带现象/判据/修法：
  privapp 白名单崩 system_server、VINTF 声明、SELinux neverallow、
  platform_app 域、xattr 标签、Direct Boot、日志通道等
- [`docs/MEASURE.md`](docs/MEASURE.md) —— 时延与准确率实测报告
