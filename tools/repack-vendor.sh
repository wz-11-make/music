#!/bin/bash
# repack-vendor.sh —— 重打包官方 vendor.img：增加 inode 数量 + 注入我们的服务
#
# 为什么需要重打包（而不是直接往官方镜像里拷文件）：
#   官方 vendor.img 是 ext4，Block 有 85MiB 空闲，但 **inode 只剩 6 个**
#   （Inode count 2496 / Free inodes 6）。我们的 Vosk 模型有 14 个文件 + 多个目录，
#   至少需要 ~20 个 inode。ext4 的 inode 总数在 mkfs 时固定，无法原地增加，
#   所以只能新建一个 inode 充足的 ext4，把官方内容原样搬过去。
#
# 为什么仍然遵守"vendor 只能用官方闭源包"：
#   所有文件都是**原样复制**官方镜像里的内容（rsync -aHAX 保留权限、xattr、
#   硬链接、符号链接、设备节点），我们不从源码重建任何 vendor 内容，
#   只是在同一份闭源数据上多放几个我们自己的文件。
#   ⇒ 永远不要 m vendorimage。
#
# 分区尺寸（venus, slot b）: 0x6256C000 = 1,650,036,736 字节
#
# 用法: ./repack-vendor.sh [输出路径]
set -eu

OFFICIAL=~/lineage/official/imgs/vendor.img
STAGE=~/lineage/source/out/target/product/venus/vendor
MODEL_SRC=~/lineage/source/vendor/music/prebuilt/model/vosk-model-small-cn
RC_SRC=~/lineage/source/vendor/music/hal/native_voice_service.rc  # 已废弃(rc 随 system 模块安装)
OUT=${1:-$HOME/lineage/deliverables/music/vendor_mod.img}

PART_SIZE=1650036736          # fastboot getvar partition-size:vendor_b
MKFS_ARGS=(-b 4096 -N 12000 -I 256 -O ^has_journal,extent,dir_index,filetype,ext_attr,large_file,huge_file,dir_nlink,extra_isize,sparse_super)

for f in "$OFFICIAL"; do
    [ -e "$f" ] || { echo "!! 缺 $f"; exit 1; }
done
# 注：native_voice_service / bootlog / libvosk / AIDL ndk 库 都已挪到 /system
#    （因为要链 libaaudio，而它没有 vendor 变体），本脚本只注入模型与 build.prop。
[ -d "$MODEL_SRC" ] || { echo "!! 缺模型目录"; exit 1; }

echo "== 1. 建一个 inode 充足的空白 ext4 (尺寸=分区大小 $PART_SIZE) =="
rm -f "$OUT"
truncate -s "$PART_SIZE" "$OUT"
sudo mkfs.ext4 -q -F -L vendor "${MKFS_ARGS[@]}" "$OUT"
sudo tune2fs -c 0 -i 0 -m 0 "$OUT" >/dev/null 2>&1 || true   # -m 0: 不留 root 保留块(Android 镜像惯例)
echo "   $(sudo dumpe2fs -h "$OUT" 2>/dev/null | awk '/Inode count|Free inodes|Block count/{printf "%s=%s ", $1, $3}')"

echo "== 2. 挂载官方镜像与新镜像 =="
OLD=$(mktemp -d); NEW=$(mktemp -d)
sudo mount -o loop,ro "$OFFICIAL" "$OLD"
sudo mount -o loop "$OUT" "$NEW"
cleanup() { sudo umount "$OLD" 2>/dev/null; sudo umount "$NEW" 2>/dev/null; rmdir "$OLD" "$NEW" 2>/dev/null; }
trap cleanup EXIT

echo "== 3. 原样搬运官方内容（权限/xattr/硬链接/符号链接全保留）=="
sudo rsync -aHAX --numeric-ids --info=stats1 "$OLD/" "$NEW/" 2>&1 | tail -6

echo "== 4. 注入我们的组件 =="
# 语音/Vosk 的可执行文件与库都已在 /system（见 vendor/music/hal/Android.bp），
# vendor 里只留 Vosk 模型。
sudo mkdir -p "$NEW/etc/vosk-model-small-cn"
sudo cp -a "$MODEL_SRC/." "$NEW/etc/vosk-model-small-cn/"
sudo chown -R root:root "$NEW/etc/vosk-model-small-cn"
sudo chmod -R u=rwX,go=rX "$NEW/etc/vosk-model-small-cn"

echo "== 4.4 往 /vendor/build.prop 注入调试属性 =="
# 为什么必须写 vendor 而不是 system：
#   init 的属性加载顺序是 <system> → system_ext → vendor/default.prop → vendor/build.prop
#   → odm → product，越靠后优先级越高。官方 system_ext 里有 ro.adb.secure=1，
#   我们在 /system/build.prop 写的 0 会被它覆盖（日志实证：
#   "Overriding previous property 'ro.adb.secure':'0' with new value '1'"）。
#   vendor 镜像由我们注入，改它的 build.prop 才能真正生效 ⇒ adb 免授权。
VB="$NEW/build.prop"
if [ -f "$VB" ]; then
    grep -q "^ro.adb.secure=" "$VB" && sudo sed -i 's/^ro\.adb\.secure=.*/ro.adb.secure=0/' "$VB" \
        || echo "ro.adb.secure=0" | sudo tee -a "$VB" >/dev/null
    grep -q "^persist.sys.usb.config=" "$VB" && sudo sed -i 's/^persist\.sys\.usb\.config=.*/persist.sys.usb.config=adb/' "$VB" \
        || echo "persist.sys.usb.config=adb" | sudo tee -a "$VB" >/dev/null
    echo -n "   vendor/build.prop: "; sudo grep -E "^(ro\.adb\.secure|persist\.sys\.usb\.config)=" "$VB" | tr '\n' ' '; echo
else
    echo "   !! /vendor/build.prop 不存在"
fi

echo "== 4.5 写 SELinux xattr =="
# Android 镜像在构建时(mkuserimg_mke2fs -C file_contexts)就把标签写进文件的
# security.selinux 扩展属性；手工拷进去的文件是 unlabeled，init 连 execute 都会被拒
# (实测 avc: denied { execute } tcontext=u:object_r:unlabeled:s0)。
# 标签取值依据设备上官方同类文件的实际标签 (ls -Z)：
#   /vendor/bin 服务二进制 → 专属 *_exec 标签，用于触发域切换
#   /vendor/lib64/*.so     → vendor_file
#   /vendor/etc/init/*.rc  → vendor_configs_file
#   /vendor/etc/**         → vendor_configs_file
sudo python3 - "$NEW" <<'PYEOF'
import os, sys
root = sys.argv[1]
targets = {}   # 二进制/库/rc 已挪到 /system，vendor 侧只剩模型需要打标签
model = os.path.join(root, "etc/vosk-model-small-cn")
for t, ctx in targets.items():
    p = os.path.join(root, t)
    os.setxattr(p, b"security.selinux", ctx.encode() + b"\x00", os.XATTR_REPLACE if False else 0)
# 注意：os.walk(model) 只会产出 model 的**子项**，不含 model 目录本身。
# 漏了它 → avc: denied { search } name="vosk-model-small-cn" tcontext=unlabeled:s0
# （实测：服务因此 restarting，VoskRecognizer 报 model load failed）
os.setxattr(model, b"security.selinux", b"u:object_r:vendor_configs_file:s0\x00")
for dirpath, dirnames, filenames in os.walk(model):
    for name in dirnames + filenames:
        p = os.path.join(dirpath, name)
        os.setxattr(p, b"security.selinux", b"u:object_r:vendor_configs_file:s0\x00")
# 回读验证
for t in targets:
    p = os.path.join(root, t)
    print("   ", t, "->", os.getxattr(p, b"security.selinux").rstrip(b"\x00").decode())
PYEOF

echo "== 4.6 给 vendor_sepolicy.cil 追加一条 allow（controlC0）=="
# /dev/snd/controlC0 的类型是 vendor_aid_audio_device（vendor 侧定义），
# plat 策略编译期引用不到它，所以这条 allow 只能写进 vendor 策略里。
# mixer_open(0) 被拒 → 录音路由设不上 → pcm_read 报 "cannot prepare channel: EINVAL"。
# 已用 host 上的 secilc 预编译验证：追加后策略能正常编过。
VCIL="$NEW/etc/selinux/vendor_sepolicy.cil"
if [ -f "$VCIL" ]; then
    if ! sudo grep -q "allow native_voice vendor_aid_audio_device" "$VCIL"; then
        sudo tee -a "$VCIL" >/dev/null <<'EOF'

; --- native_voice 需要 /dev/snd/controlC0 (mixer_open) ---
(allow native_voice vendor_aid_audio_device (chr_file (open read write ioctl getattr map)))
EOF
        echo "   已追加 allow native_voice vendor_aid_audio_device"
    else
        echo "   已有该规则，跳过"
    fi
else
    echo "   !! 找不到 $VCIL"
fi

echo "== 5. 校验 =="
echo -n "   模型: "; sudo find "$NEW/etc/vosk-model-small-cn" -type f | wc -l; sudo du -sh "$NEW/etc/vosk-model-small-cn"
echo -n "   关键官方件仍在: "; for x in bin/hw/android.hardware.audio.service lib64/libnativeloader.so etc/selinux/vendor_sepolicy.cil; do sudo test -e "$NEW/$x" && echo -n "$x✓ "; done; echo
echo -n "   剩余空间: "; df -h "$NEW" | tail -1 | awk '{print $4}'
echo -n "   剩余 inode: "; df -i "$NEW" | tail -1 | awk '{print $4}'

cleanup; trap - EXIT

echo "== 6. 产物 =="
echo "   $OUT  $(stat -c%s "$OUT") 字节"
echo "   sha256: $(sha256sum "$OUT" | cut -d' ' -f1)"
echo "REPACK_OK"
