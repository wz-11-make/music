# 踩坑记录 —— 系统服务 / AIDL / SELinux / 启动

每条按「现象 → 判据 → 修法」记。都是这台 Xiaomi 11 / LineageOS 23.2 (Android 16) 上实测撞到的。

---

## 1. privapp 权限白名单缺失 → system_server 每 5 秒崩一次

**现象**：`boot_completed` 永远 0，system_server 的 pid 每 5 秒换一个；`logcat -b crash` 里是
`FATAL EXCEPTION IN SYSTEM PROCESS`。

**判据**：异常栈是
`AppIdPermissionPolicy.onSystemReady` 抛出的
`IllegalStateException: Signature|privileged permissions not in privileged permission allowlist: {com.android.systemmusic (...): REBOOT, SCHEDULE_EXACT_ALARM}`。
这是致命异常，直接打死 system_server，zygote 拉起新的 → 循环。

**修法**：在 `/system/etc/permissions/privapp-permissions-systemmusic.xml` 里声明 App 申请的
`signature|privileged` 权限。**不能漏**（漏一个就崩），也**不能多写**（PMS 会校验应用没申请的权限并报错）。

---

## 2. Stable AIDL HAL 必须在 VINTF manifest 声明

**现象**：`publishBinderService` 时抛 `IllegalArgumentException: VINTF declaration error`，
SystemServiceManager 打 `BOOT FAILURE starting ...`。

**判据**：`ServiceManager.addService` → `meetsDeclarationRequirements` →
`Stability::requiresVintfDeclaration(binder)`（`@VintfStability` 的接口为 true）→
`isVintfDeclared(name)` 在 manifest 的 `hasAidlInstance(pkg, iface, instance)` 里查不到。

**修法**：接口是 `@VintfStability`（`aidl_interface{ stability: "vintf" }`）时，在
**framework manifest**（`system/libhidl/vintfdata/manifest.xml`，即 `/system/etc/vintf/manifest.xml`
的输入）里声明 `<hal format="aidl"><name>...</name><version>1</version><interface>...</interface></hal>`。
发布方是 system_server（框架进程），所以写 framework 而不是 vendor manifest。

---

## 3. 未冻结的 AIDL 接口会被 assemble_vintf 静默丢掉

**现象**：manifest 里加了条目，`assemble_vintf` 没报错，但生成的 manifest 里条目没了。

**判据**：`assemble_vintf` 的提示：`declaring V1 of a new unfrozen interface ... which is not allowed in this release configuration`。
它直接把未冻结接口的 AIDL HAL 条目剔除。

**修法**：`m vendor.myhardware.voice-freeze-api` 把接口冻结成 v1（生成 `aidl_api/<pkg>/1/`），再编。

---

## 4. 服务名的格式会影响 servicemanager 的行为

**现象**：服务未发布时，servicemanager 每秒打 `Tried to start aidl service ... as a lazy service`，
让 init 去 `ctl.interface_start`，init 找不到就失败刷屏。

**判据**：`isVintfDeclared` 用 `AidlName::fill(name)` 按 `<pkg>.<Iface>/<instance>` 解析，
名字不带 HAL 命名法就解析失败。HAL 命名的名字（`vendor.myhardware.voice.IVoiceRecognitionService/default`）
会被 servicemanager 当 lazy AIDL HAL，服务没起来时就去触发启动。

**修法**：VINTF 声明接口用 HAL 命名法的服务名；服务在 onStart 里及时发布。

---

## 5. service_contexts 是首次匹配

**现象**：自定义的 `u:object_r:voice_controller_service:s0` 不生效，服务标签是
`default_android_service`。

**判据**：`service_contexts` 末尾有一条 `* u:object_r:default_android_service:s0`；
规则按首次匹配，写在其后的条目永远命中不到。

**修法**：自定义条目必须写在 `*` 兜底之前。

---

## 6. SELinux：coredomain 与 system_file_type

**现象**：二进制放到 `/system/bin` 后，构建时 neverallow 报错
（`domain.te:1212` 附近：非 coredomain 不得执行 `system_file_type`）。

**判据**：exec 类型是 `system_file_type` 的域必须属于 `coredomain`。

**修法**：`type native_voice, domain;` + `type native_voice_exec, exec_type, system_file_type, file_type;`
+ `typeattribute native_voice coredomain;` + `init_daemon_domain(native_voice)`。

同理：`read_runtime_log_tags()` 撞过 `logd.te:33` 的 neverallow（该宏只给白名单域）——
改 `unix_socket_connect(native_voice, logdr, logd)` 读 logcat。

---

## 7. 平台签名 App 落在 platform_app 域（不是 priv_app）

**现象**：App 里 `ServiceManager.getService("com.myServer.ISystemController/default")`
返回 **null**（不抛异常），日志里 App 重试 21 次全是 `binder=null / not found in ServiceManager`。

**判据**：`ps -AZ` 看 App 的上下文是 `u:r:platform_app:s0`。`seapp_contexts` 是首次匹配：
`user=_app seinfo=platform → platform_app`（约 189 行）**排在**
`user=_app isPrivApp=true → priv_app`（约 191 行）之前。平台签名的 App 落在 platform_app。

**修法**：给 `platform_app` 补 `allow platform_app voice_controller_service:service_manager find;`。

---

## 8. file_contexts 与 xattr：手工注入的文件是 unlabeled

**现象**：手工拷进镜像的文件，init 一执行就
`avc: denied { execute } ... tcontext=u:object_r:unlabeled:s0`。

**判据**：镜像构建时 `mkuserimg_mke2fs -C file_contexts` 会把标签写进文件的
`security.selinux` xattr；直接 cp 的文件没有这个 xattr。

**修法**：注入时用 `os.setxattr(path, b"security.selinux", ctx + b"\0")` 补标签，
并回读校验原有文件的标签没有被改动。

---

## 9. SystemService 的发布时机：onStart 不是 onBootPhase

**现象**：日志里只有 `Lifecycle ctor`，没有 `Services published`，服务根本没发布，也没报错。

**判据**：`startService(VoiceRecognitionManagerService.Lifecycle.class)` 放在
`SystemServer.startOtherServices()` 的末尾，而 `PHASE_ACTIVITY_MANAGER_READY` 早已在该方法前半分发完 →
我的 `onBootPhase(PHASE_ACTIVITY_MANAGER_READY)` 永远不会被调。

**修法**：在 **`onStart()`** 里 `publishBinderService(...)`。

---

## 10. system 与 system_ext 必须同版本

**现象**：只更新 system 时，system_server 起不来 / 属性还是旧值。

**判据**：`system_ext` 里的 `build.prop` 提供 `ro.adb.secure` 等属性；
framework 侧的组件版本必须一致。

**修法**：自编译后 `system` 和 `system_ext` 一起更新。

---

## 11. ro.adb.secure / ro.debuggable 的属性覆盖顺序

**现象**：改了 `ro.adb.secure=0` 不生效；设了 `WITH_ADB_INSECURE` 也没用。

**判据**：
- `ro.adb.secure=1` 来自 `vendor/lineage/config/common.mk` 里的
  `PRODUCT_SYSTEM_EXT_PROPERTIES`（落在 system_ext）；
- **product 配置（common.mk）的求值早于 BoardConfig**，在 BoardConfig 里设 `WITH_ADB_INSECURE` 的 `ifdef`
  看不到 → 直接改 `vendor/lineage/config/common.mk` 的对应分支；
- `PRODUCT_NOT_DEBUGGABLE_IN_USERDEBUG := true` 会把 `ro.debuggable` 压成 0，一并去掉。

**修法**：改 common.mk 让 `ro.adb.secure=0` 且保持 `ro.debuggable=1`；system 与 system_ext 同刷。

---

## 12. USB 枚举：mtp 函数坏了会让整个 gadget 消失

**现象**：设备上 `lsusb` 什么都没有，adb 也不枚举。

**判据**：`persist.sys.usb.config=mtp,adb`，MTP 函数在 system_server 崩溃循环时起不来，
整个 USB gadget 不暴露。

**修法**：改成 `persist.sys.usb.config=adb`。adbd 是原生服务，不依赖 system_server。

---

## 13. Direct Boot：重启后不滑屏，HOME 解析不到

**现象**：`am start` 报 `Error type 3: Activity class does not exist`；屏幕黑+导航条；
HOME 不是自己的 App。

**判据**：`dumpsys user` 显示 `State: RUNNING_LOCKED`。此时只有 directBootAware 组件可解析，
HOME 落到 `FallbackHome`。

**修法**：滑屏解锁（`RUNNING_UNLOCKED`）后 App 自动作为默认桌面启动；不是没装、不是崩。

---

## 14. 无 adb 时的日志通道：/metadata

**现象**：没有 adb、`/data` 是 FBE 加密、`pstore` 空、没有 oem log 命令。

**判据**：`/metadata` 未加密，recovery 可挂载读取。

**修法**：`bootlog` 守护进程周期性把 `klogctl(READ_ALL)` 快照和 logcat（liblog reader）
写到 `/metadata/bootlog.txt`、`/metadata/logcat.txt`。注意：
`klogctl(READ)` 阻塞跟随会卡死工具（别误判内核挂了）；`rename()` 需要 `remove_name` 权限被拒时直接写；
`ro.logd.kernel=true` 会把 logcat 镜像进内核环形缓冲，缓冲小会被刷屏冲爆，别用。
