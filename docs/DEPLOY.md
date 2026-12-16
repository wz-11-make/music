# SystemMusic2 部署到 venus（小米 11 / LineageOS 23.2 / Android 16）

> ⚠️ **这份文档描述的是最初的方案（vendor 侧 /vendor/bin + tinyalsa 裸开 PCM），
> 已被最终实现取代。** 最终版把守护进程挪到 `/system/bin` 并改用 AAudio
> （原因见 `PITFALLS.md` 第 12 节）。保留此文是为了留住早期的构建/刷机经验
> （动态分区、xattr、privapp 白名单等），这些结论仍然有效。


> 本文记录的每条结论都附了验证方式。凡是没上机实测过的，明确标 **待验证**。

## 1. 目标结构

```
vendor 侧                                  system 侧
┌──────────────────────────┐   AIDL    ┌───────────────────────────────┐
│ /vendor/bin/               │  HAL      │ system_server                  │
│   native_voice_service     │ ────────► │  VoiceRecognitionManagerService │
│   (tinyalsa 采集 + Vosk)   │ ◄──────── │  ├─ IVoiceRecognitionService   │
│ /vendor/lib64/libvosk.so   │  回调      │  └─ ISystemController          │
│ /vendor/etc/               │           └───────────┬───────────────────┘
│   vosk-model-small-cn/     │                       │ 回调
└──────────────────────────┘                       ▼
                                        /system/priv-app/SystemMusic/
                                        (platform 签名, 真正执行动作)
```

职责划分（读源码确认，不是推测）：

| 组件 | 做什么 | 不做什么 |
|---|---|---|
| `native_voice_service` | 麦克风采集、Vosk 识别、把文本送进 system_server | 不做命令匹配 |
| `VoiceRecognitionManagerService` | 文本 → 模糊匹配 → 生成 action JSON；TTS 反馈；广播给 App | **不执行任何动作**（`VoiceCommandExecutor` 全文没有 AudioManager/WifiManager/startActivity） |
| `SystemMusic` (App) | `VoiceCommandDispatcher` 真正执行（播放/音量/亮度/截图/开关机） | 不做识别 |

## 2. 集成落点（全部新增，除最后一行的 patch）

| 路径 | 内容 |
|---|---|
| `vendor/music/music.mk` | `PRODUCT_PACKAGES += native_voice_service SystemMusic`，并 inherit prebuilt |
| `vendor/music/aidl/` | `vendor.myhardware.voice` AIDL HAL（vintf 稳定，已冻结 API） |
| `vendor/music/hal/` | vendor 侧 `cc_binary` + init rc |
| `vendor/music/prebuilt/` | `libvosk`（soong 预编译模块）+ Vosk 中文模型 + `prebuilt.mk` |
| `vendor/music/app/` | `SystemMusic.apk`（预签名）+ `android_app_import` |
| `vendor/music/system_service/` | `ISystemController_aidl` + `voice-recognition-service` 两个 java_library |
| `vendor/music/sepolicy/` | HAL 域、服务类型、`priv_app` 查服务的放行 |
| `device/xiaomi/venus/device.mk` | 末尾 inherit `vendor/music/music.mk` |
| `device/xiaomi/sm8350-common/BoardConfigCommon.mk` | `SYSTEM_EXT_PRIVATE_SEPOLICY_DIRS += vendor/music/sepolicy` |
| `frameworks/base/services/Android.bp` | `static_libs` 加 `voice-recognition-service` |
| `frameworks/base/.../SystemServer.java` | import + 在 `startOtherServices` 末尾 `startService(Lifecycle.class)` |

## 3. 三个必须记住的构建坑

### 3.1 `android_app_import` 的 `preprocessed` vs `presigned`

targetSdk ≥ 30 的预签名 APK 必须写 `preprocessed: true`：

```
error: Prebuilt, presigned apks with targetSdkVersion >= 30 must set preprocessed: true
```
而且 **不能同时写 `presigned: true`**（这是被 `preprocessed` 隐含的）：

```
error: One and only one of certficate, presigned (implied by preprocessed),
       and default_dev_cert properties must be set
```

### 3.2 预编译 `.so` 必须显式声明 `shared_libs`

soong 的 `check_elf_file` 会逐个核对 `DT_NEEDED`：

```
error: DT_NEEDED "liblog.so" is not specified in shared_libs.
note:   Android.bp: shared_libs: ["libc", "libdl", "liblog", "libm"],
```

### 3.3 `java_library` 里 .aidl 的 import 根目录 = **模块目录**

同包跨文件引用**也要写 `import`**，否则：

```
ERROR: Couldn't find import for class IVoiceCommandCallback
```
所以 `com/myServer/ISystemController.aidl` 开头必须有
`import com.myServer.IVoiceCommandCallback;`，且文件路径要严格对齐包名
（`<module_dir>/com/myServer/*.aidl`），不能放在 `aidl/` 子目录下。

### 3.4 `aidl_interface` 必须先冻结 API

```
API dump for the current version of AIDL interface vendor.myhardware.voice does not exist.
Run "m vendor.myhardware.voice-update-api"
```
跑一次即可，会在 `aidl_api/` 下生成冻结副本。

## 4. 构建与刷机

```bash
# 增量（改 java/bp 之后；注意改动涉及 frameworks/base，会触发较大范围重编）
cd ~/lineage/source
m systemimage vendorimage
```

> **代价警告**：在树里新增/删除文件会改 glob，触发 soong 全树重分析（实测 6–9 分钟）。
> 批量改完再编，不要一次一个文件。

```bash
# 刷机：vendor 是 super 里的逻辑分区，必须在 fastbootd 刷
./deliverables/tools/flash-system.sh out/target/product/venus/system.img
PART=vendor ./deliverables/tools/flash-system.sh out/target/product/venus/vendor.img
```
两个分区都要刷（vendor 里有 native 服务、libvosk、66MB 模型；system 里有 services.jar 和 APK）。

## 5. 上机验证

```bash
./deliverables/music/verify-music.sh
```

关键判据（缺一不可）：

1. `init.svc.native_voice_service = running`
2. `logcat -s VoskRecognizer` 出现 `init ok, nlsml=2` ← 模型加载成功
3. `logcat -s VoiceHalClient` 出现 `Connected to system_server HAL service`
4. `service list | grep myServer` 非空
5. `logcat -s VoiceCmdReceiver` 出现 `CONNECTED: callback registered`（需先打开一次 App）

## 6. 已知风险（按可能性排序）

### 6.1 【高】tinyalsa 直接开 PCM 可能读到静音

源码写死 `pcm_open(card 0, device 0, PCM_IN)`（`AAudioCapturer.cpp:11-13`）。
设备上 `pcmC0D0c` **确实存在**（已验证），但 Qualcomm 平台的录音通路通常由 audio HAL
在真正 `AudioRecord` 时才配置。直接打开**可能成功但只会读到 0**。

判据：`logcat -s VoskRecognizer` 有 `init ok`，但 `[STAT]` 行里 `partial=null` 永不变化。

若命中，退路是改用 `AudioRecord`/AAudio（JNI）采集，而不是 tinyalsa 直采。

### 6.2 【中】App 用反射调 `ServiceManager.getService`

`VoiceCommandReceiverService.kt` 用 `Class.forName("android.os.ServiceManager")`。
隐藏 API 限制对**platform 签名的 priv-app** 应豁免（ART 的 hiddenapi 访问上下文会判为
`kPlatform`），**待验证**：`logcat -s VoiceCmdReceiver` 若出现
`ServiceManager class not found` / `NoSuchMethodException`，即说明未豁免。

### 6.3 【低】`android.permission.ADD_SERVICE` 不存在

APK 申请了这个权限，但 Android 16 的 `framework-res` 里**没有这个权限**
（`ADD_*` 只有 `ADD_TRUSTED_DISPLAY` / `ADD_ALWAYS_UNLOCKED_DISPLAY` / `ADD_MIRROR_DISPLAY`）。
PMS 只会打一条 "Unknown permission"，**无害**。App 代码里也没有调用 `addService`
（只 `getService`），所以不影响功能。属于可清理的死声明。

### 6.4 【低】`vosk_recognizer_set_nlsml` 是 no-op

它在 `max_alternatives_ == 0`（默认值，本项目从未修改）下不生效，输出一直是
`{"text": "..."}`。所以现状没问题；但**将来若有人加 `set_max_alternatives(N>0)`**，
输出会立刻变成 XML，而 `hasVoskContent()` 只认 JSON → `new JSONObject(text)` 抛异常
被 `catch(Exception e){}` 静默吞掉 → XML 当识别文本传下去。建议提前把
`vosk_recognizer_set_nlsml(rec, 2)` 删掉（或传 0）。

### 6.5 【低】App 必须在前台/进程存活时才受控

`VoiceCommandReceiverService` 由 `SystemMusicApp.onCreate()` 启动，只有 App 进程活着
才注册了回调。system_server 收到语音、匹配出 action 后无人执行。
**待办**：若要"随时可语音控制"，需让 App 常驻（BOOT_COMPLETED 接收器 + 前台服务）。

## 7. 与旧 agent 项目的关系

旧项目（Agent UI / AgentService / agentd，P13–P20）的改动已**全部撤出源码树**：

- `frameworks/base` 4 个文件 `git checkout` 复原，删掉未跟踪的
  `AgentSmallWindowLaunchParamsModifier.java`
- `system/sepolicy/private/agent_plat.te` 删除
- `device/xiaomi/venus/device.mk`、`sm8350-common/BoardConfigCommon.mk` 复原
- `vendor/agent/`（1.6GB）整体移到 `~/lineage/archive/agent-P13-P20/tree-vendor-agent`

复原依据的 patch 全部留在 `~/lineage/archive/agent-P13-P20/patches/`，可回滚。
