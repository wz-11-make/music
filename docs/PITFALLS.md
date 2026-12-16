# 部署踩坑记录（P20 → SystemMusic2）

> 每一条都附「现象 → 判据 → 修法」。按发生顺序排列，不是按重要性。

---

## 1. 自编译 vendor.img 绝对不能刷

**现象**：刷了 `m vendorimage` 产出的 vendor.img 后，设备卡在 fastboot，进不了系统；`slot-retry-count:b` 耗尽、`slot-unbootable:b:yes`，bootloader 自动切到空槽 a，彻底起不来。

**判据**：
```bash
# 自编译 vs 官方，大小就不是一份东西
ls -l out/target/product/venus/vendor.img      # 1,464,942,980
ls -l ~/lineage/official/imgs/vendor.img       # 1,583,869,952
```
差 120MB，说明自编译的 vendor 缺内容（HAL、固件、keymaster 等）。这台机器 **vendor 只能用官方闭源包**。

**修法**：新增功能一律**注入**官方 vendor.img，不从源码重建。见 `repack-vendor.sh`。

---

## 2. 注入 vendor 的两个隐藏门槛

### 2.1 inode 不够（不是空间不够）

**现象**：往官方 vendor.img 里拷 66MB 模型，报 `设备上没有空间`，但 `dumpe2fs` 显示 Block 还有 85MiB 空闲。

**判据**：
```bash
sudo dumpe2fs -h vendor.img | grep -E "Inode count|Free inodes"
# Inode count: 2496 / Free inodes: 6     ← 只剩 6 个 inode
```
官方镜像按实际文件数精确分配 inode，**ext4 的 inode 总数在 mkfs 时固定，不能原地增加**。

**修法**：新建一个 inode 充足的 ext4（`mkfs.ext4 -N 12000 -I 256 -m 0`），用 `rsync -aHAX --numeric-ids` 把官方内容原样搬过去，再注入。见 `repack-vendor.sh`。

### 2.2 SELinux 标签在 xattr 里，手工拷贝会丢

**现象**：注入后服务起不来，logcat 里
```
avc: denied { execute } name="native_voice_service" tcontext=u:object_r:unlabeled:s0
```
init 连 execute 都被拒。

**判据**：Android 镜像在构建时（`mkuserimg_mke2fs -C file_contexts`）就把标签写进文件的 `security.selinux` **扩展属性**，不是靠运行时 restorecon。手工 `cp`/`install` 进去的文件是 `unlabeled`。

**修法**：注入后用 Python 写 xattr（`setfattr` 在这台机器上没装，`attr` 包缺失）：
```python
os.setxattr(path, b"security.selinux", b"u:object_r:vendor_file:s0\x00")
```
标签取值要**照设备上官方同类文件的实际标签**（`ls -Z`）抄，不要凭想象：
| 路径 | 官方实际标签 |
|---|---|
| `/vendor/bin/<服务二进制>` | 各自的 `*_exec` |
| `/vendor/lib64/*.so` | `vendor_file` / `same_process_hal_file` |
| `/vendor/etc/init/*.rc` | `vendor_configs_file` |
| `/vendor/etc/**` | `vendor_configs_file` |

**验证**：重打包后必须逐文件回读 xattr，并确认官方 2481 个文件的标签**一个没变**。

---

## 3. 换 ROM 签名必须擦 userdata

**现象**：`system_server` 每次启动就 Fatal：
```
java.lang.IllegalStateException: Signature mismatch on system package
org.lineageos.lineageparts for shared user SharedUserSetting{... android.uid.system/1000}
```
位置在 `PackageManagerService.<init>` → `initSystemApps` → `reconcilePackages`。

**判据**：官方 LOS 用 LineageOS 发布密钥签名，自编译用 AOSP 测试密钥。`/data/system/packages.xml` 里存着旧 ROM 的签名记录，换 ROM 必然冲突。

**修法**：`fastboot -w`。**但注意 `fastboot -w` 只擦 userdata，不擦 metadata**（实测只输出 `Erasing 'userdata'`）。metadata 里有 vold 加密密钥，必须手动补：
```
fastboot erase userdata
fastboot erase metadata
fastboot erase misc
```

---

## 4. USB 不枚举：gadget 里的 mtp 会带死 adb

**现象**：系统起来（看得到开机 logo/动画）但 `lsusb` 里**完全没有设备**，adb/fastboot 都不认。

**判据 → 修法**：`persist.sys.usb.config=mtp,adb` 时，MTP 函数依赖 system_server/MediaProvider；在 system_server 崩溃循环的情况下整个 gadget 都不暴露，连 adb 一起没了。改成**只开 adb**：
```
persist.sys.usb.config=adb
```
改完立刻枚举（`18d1:4e11`），adbd 也就可用 —— **`adbd` 是原生服务，不依赖 system_server**，这是崩溃状态下唯一能进系统的通道。

---

## 5. `ro.adb.secure` 改不对的两个陷阱

### 5.1 写在 BoardConfig 的 `WITH_ADB_INSECURE` 无效

`vendor/lineage/config/common.mk` 里：
```makefile
ifdef WITH_ADB_INSECURE
    PRODUCT_SYSTEM_EXT_PROPERTIES += ro.adb.secure=0
else
    PRODUCT_SYSTEM_EXT_PROPERTIES += ro.adb.secure=1
    PRODUCT_NOT_DEBUGGABLE_IN_USERDEBUG := true   # ← ro.debuggable=0 的真正来源
endif
```
**product 配置求值早于 BoardConfig**，所以 BoardConfig 里 `WITH_ADB_INSECURE := true` 传不进去（实测无效，属性仍为 1）。必须直接改 `common.mk` 的 else 分支。

### 5.2 属性写对分区才有用

`ro.adb.secure` 落在 **`PRODUCT_SYSTEM_EXT_PROPERTIES` → system_ext.img**。只刷 system 不生效。
`ro.debuggable` 在 system.img。

两个都要改、两个分区都要刷，才能同时拿到「adb 免授权」和「adb root」。

### 5.3 adbd 的免授权条件（源码依据）

`packages/modules/adb/daemon/main.cpp:224`：
```cpp
bool device_unlocked = GetProperty("ro.boot.verifiedbootstate","") == "orange";
if (device_unlocked || ANDROID_DEBUGGABLE || __android_log_is_debuggable()) {
    auth_required = GetBoolProperty("ro.adb.secure", false);
}
```
设备是 `orange`（已解锁）满足条件，所以只需 `ro.adb.secure=0`。若该 `if` 不成立，`auth_required` 保持默认 `true`，属性改了也没用。

---

## 6. 拿启动日志的四条路，只有一条通

| 通道 | 结果 |
|---|---|
| `adb logcat` | ❌ system_server 崩溃时 adb 未授权，弹窗都出不来 |
| `pstore` / `/proc/last_kmsg` | ❌ 空（没有内核 panic） |
| `fastboot oem lks / log / dump-log` | ❌ 全部 `unknown command` |
| mtdoops（`/dev/block/sda15`） | ❌ 只在 oops 时转存，内容是 11-07 的旧记录 |
| **`/metadata`（自建 bootlog）** | ✅ **唯一可用**，未加密、recovery 可挂载 |

**实现**：`bootlog` 服务（vendor 注入，`native_voice` 域）
1. 周期 `klogctl(SYSLOG_ACTION_READ_ALL)` 快照内核环形缓冲 → `/metadata/bootlog.txt`
2. 用 liblog reader API 读 logd → `/metadata/logcat.txt`（Java 崩溃栈只在这里）

**必须避开的三个坑**：
- **别用 `klogctl(READ)` 阻塞跟随**：第一版这么写，文件停在第 3.6 秒，看起来像内核冻住了；实际是 bootlog 自己 dump 完就死了，`/metadata/aconfig` 的 pb 文件时间戳证明系统还在跑。**工具死了不能当成被测对象死了。**
- **`rename()` 需要 `remove_name`/`rename` 权限**：只给 `{ search write add_name }` 时 rename 静默失败，`.bootlog.tmp` 一直更新、`bootlog.txt` 永不出现。
- **`ro.logd.kernel=true` 帮倒忙**：logcat 会镜像进 kmsg，但 `log_buf_len` 只有 256K，音频/摄像头驱动刷屏瞬间冲爆缓冲，Java 栈全被挤掉。要读 logcat 就用 liblog reader，别走内核日志。

---

## 7. AIDL 服务的命名会触发 servicemanager 的惰性拉起

**现象**：每秒一条
```
init: Control message: Could not find 'aidl/vendor.myhardware.voice.IVoiceRecognitionService/default'
      for ctl.interface_start from pid: xxx (servicemanager)
servicemanager: Tried to start aidl service ... as a lazy service, but was unable to.
```

**判据**：服务名用了 `vendor.<pkg>.<Iface>/<instance>` 这种 **HAL 实例命名法**，又有客户端在 `waitForService`，servicemanager 就按 lazy AIDL HAL 处理，让 init 去 `ctl.interface_start`。但这个服务的发布者是 **system_server**，init 根本没有对应 service 可起 → 无限失败。

**修法**：由 system_server 发布的服务不要用 HAL 命名法，改成 `com.myServer.IVoiceRecognition/default` 之类。

**附带**：`service_contexts` 是**首次匹配**语义，自定义条目必须写在末尾那条 `* u:object_r:default_android_service:s0` **之前**，写在后面等于没有。

---

## 8. 构建与刷机的节奏

- 改 `frameworks/base/services` 或 `services.jar` 相关 → 触发全量 dexpreopt（实测 6–10 分钟）
- 改 `system_ext` 属性 → 重编 SystemUI 等（约 4 分钟）
- 纯 vendor 侧（`m bootlog`）→ 10–15 秒
- **镜像目标名**：`systemimage` / `systemextimage`（不是 `system_extimage`）
- 刷机一律在 fastbootd 刷逻辑分区；system/vendor/system_ext 都是 super 里的逻辑分区
- USB 大文件传输约 50% 概率报 `Error reading sparse file`，**重试即可**，不是镜像坏了

## 9. 救砖材料

```bash
~/lineage/official/payload.bin          # 完整官方 OTA payload
~/lineage/official/imgs_full/           # 解包后的 28 个官方镜像（5.4G）
```
解包方式：`payload_dumper` 是包不是脚本，用
```bash
PYTHONPATH=~/lineage/tools/pdtool python3 -c "
import sys; sys.argv=['d','~/lineage/official/payload.bin','--out','/tmp/offdump']
from payload_dumper.dumper import main; main()"
```

---

## 10. priv-app 申请 privileged 权限必须配白名单，否则 system_server 直接崩

**现象**：把 SystemMusic 装进 `/system/priv-app/` 后，系统每 5 秒崩一次、`boot_completed` 永远为 0、开机 logo 一直转。

**判据**（`adb logcat -b crash`）：
```
java.lang.IllegalStateException: Signature|privileged permissions not in privileged
permission allowlist: {com.android.systemmusic (/system/priv-app/SystemMusic):
android.permission.REBOOT, android.permission.SCHEDULE_EXACT_ALARM}
    at AppIdPermissionPolicy.onSystemReady
    at PermissionService.onSystemReady
    at PermissionManagerService.systemReady
    at SystemServer.startOtherServices
```
**这是致命错误，不是警告** —— 在 enforce 模式下直接让 system_server 在 `systemReady()` 抛异常。

**两个常见误判**：
1. 「platform 签名就自动有特权」—— 错。`signature` 和 `privileged` 是两条独立的授予路径，平台签名只满足前者。
2. 「白名单只针对纯 privileged 权限，本清单里没有所以不需要」—— 错。`REBOOT` 是 `signature|privileged`，`SCHEDULE_EXACT_ALARM` 同类，都**必须**进白名单。

**修法**：`/system/etc/permissions/privapp-permissions-<pkg>.xml`
```xml
<permissions>
    <privapp-permissions package="com.android.systemmusic">
        <permission name="android.permission.REBOOT"/>
        <permission name="android.permission.SCHEDULE_EXACT_ALARM"/>
    </privapp-permissions>
</permissions>
```
**不能多写应用没申请的**（PMS 会报错），**不能漏**（漏一个就崩）。

**怎么快速确认是不是这条**：把 APK 从 `PRODUCT_PACKAGES` 去掉重编，能正常开机就说明是它。

---

## 11. system 与 system_ext 必须同版本

**现象**：只刷自编译 system、保留官方 system_ext 时，system_server 同样 5 秒一崩，且 kmsg 里看不到任何 avc/异常原因（因为 Java 栈在 logcat，而当时 adb 未授权）。

**判据**：`out/target/product/venus/system_ext/etc/build.prop` 与官方 `system_ext` 是不同构建产物；`system_ext.img` 大小差 100MB+（447MB vs 561MB）。

**修法**：system 和 system_ext **必须一起刷**（都是同一个构建的输出）。崩溃栈只能从 logcat 看，而 logcat 需要 adb，adb 需要 `ro.adb.secure=0`（见第 5 节）——所以这两件事是耦合的：**先把 adb 打通，才可能看到 system_server 的 Java 崩溃栈**。

---

## 12. 这台机器上不能绕过 Audio HAL 裸开 PCM（必须走 AAudio）

**现象**：Vosk 守护进程用 tinyalsa 直接 `pcm_open(0,0,PCM_IN,...)` 后，`pcm_read` 无限失败：

```
E AAudioCapturer: pcm_read failed: cannot prepare channel: Invalid argument
（内核同期）E LAHAINA Media1: ASoC: no backend DAIs enabled for LAHAINA Media1
```

**第一层原因**：capture 前端 MultiMedia1 没有接后端 DAI。官方 HAL 在录音前会 apply
`vendor/etc/audio/sku_lahaina/mixer_paths.xml` 的 `audio-record` 路径
（第 2021 行，只有一条 `MultiMedia1 Mixer TX_CDC_DMA_TX_3 = 1`）。
自己补上这条 mixer 路由后，错误变成：

```
E afe_apr_send_pkt: DSP returned error[ADSP_EBADPARAM]
E __afe_port_start: AFE enable for port 0xb037 failed -22
E send_afe_cal_type cal_block not found!!
```

**第二层原因**：AFE 端口启动需要 Audio HAL 提供的校准块（acdb/cal_block），
绕过 HAL 拿不到。**这条路走不通，别再试**（换 16k/48k 采样率都试过，一样）。

**修法**：改用 AAudio（`libaaudio` → audioserver → 官方 Audio HAL 开流）。
三个必须知道的前提：

1. **`libaaudio` 没有 vendor 变体**，所以守护进程必须从 `/vendor/bin` 挪到
   `/system/bin`（本机 system.img 是我们自编的，可随意改）。
2. 挪到 system 后，SELinux 域必须标 **`coredomain`** —— 否则 domain.te:1212 的
   neverallow（非 coredomain 不得执行 system_file_type）会直接让构建失败。
3. **录音权限不用担心**：`checkRecordingInternal()` 里
   `isAudioServerOrMediaServerOrSystemServerOrRootUid(uid)` 对 **AID_SYSTEM(1000)**
   直接 `PERMISSION_GRANTED`（`frameworks/av/media/utils/ServiceUtilities.cpp:159`），
   所以 rc 里 `user system` 就够，不需要申请 RECORD_AUDIO。

**AAudio 的两个坑（都踩过）**：
- `AAudioStreamBuilder_openStream` **只建流不启动**；不调 `AAudioStream_requestStart()`
  的话 `AAudioStream_read()` 会一直返回 0（超时），日志上只看到
  `captureLoop started` 之后再无声息 —— 表现和"驱动没数据"一模一样。
  验证办法：每 10 秒打一条 `audio flowing: N frames in last 10s`，
  16kHz 下正常值 = 160000 帧/10s。
- 客户端要连 `media.audio_flinger` / `media.metrics` / `audio` 等 service，
  SELinux 需 `find`；audioserver 的数据通知是**反向 binder 回调**，
  还要 `binder_call(audioserver, native_voice)`（否则 avc denied call，
  comm 是 AudioOut_xx）。

---

## 13. Direct Boot：重启后不滑屏，HOME 根本解析不到

**现象**：重启后 `cmd package resolve-activity -a MAIN -c HOME` 只返回
`com.android.settings/.FallbackHome`；`am start -n <我们的 App>` 报
`Error type 3: Activity class does not exist`；连 `com.android.launcher3` 也解析不到。

**判据**：

```bash
adb shell dumpsys user | grep State:      # State: RUNNING_LOCKED ← 就是它
adb shell cmd package query-activities --brief -a MAIN -c LAUNCHER | head
# 只有 2 个（dialer 等 direct-boot-aware 应用），不是正常的 45 个
```

**原因**：重启后用户处于 Direct Boot 锁定态（CE 存储未解锁）。此时**只有
direct-boot-aware 的组件可解析**，我们的 App 不是，所以 HOME 落到 FallbackHome，
看起来像"应用没装/起不来"。`am start` 报的 "does not exist" 也是这个过滤造成的假象。

**修法**：唤醒并上滑解锁：

```bash
adb shell 'input keyevent KEYCODE_WAKEUP; sleep 1; input swipe 720 2600 720 600 200; sleep 1; input keyevent KEYCODE_HOME'
adb shell dumpsys user | grep State:     # 应为 RUNNING_UNLOCKED
```

**注意这个操作很看时序**（实测经常要试好几次，有时第 3 次才成）。
失败时屏幕是黑屏（FallbackHome 本身就是黑的）+ 底部导航条，别误判成屏幕没亮：
`dumpsys display | grep mScreenState` 会是 `ON`、`mWakefulness=Awake`。
`locksettings set-disabled true` 反而会让状态更糟，别用。
