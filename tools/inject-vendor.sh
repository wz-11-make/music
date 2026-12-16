#!/bin/bash
# inject-vendor.sh —— 把我们的 vendor 侧组件注入「官方闭源 vendor.img」
#
# 为什么必须这么做（这是本机最重要的约束）：
#   这台小米 11 的 vendor 分区**只能用官方闭源镜像**。
#   从源码 `m vendorimage` 重建出来的 vendor.img 刷上去必挂——实测：
#   自编 vendor 1.46GiB vs 官方 1.58GiB，不是同一份东西；刷了之后
#   system 起不来，bootloader 连续 7 次启动失败把 b 槽标记成 unbootable，
#   自动切到空槽 a，最后卡在 fastboot。用完整官方 payload 才救回来。
#   ⇒ 永远不要 m vendorimage，永远不要刷自编 vendor.img。
#
#   但我们的服务需要待在 /vendor 侧（tinyalsa 直采声卡、vndk 环境）。
#   解法：以官方 vendor.img 为基底，把文件「加」进去。官方镜像有约 105MiB
#   空闲块，我们只需要 ~76MiB（模型 66 + libvosk 10 + 二进制 40KB）。
#
# 为什么不需要重新签名/重算 AVB：
#   设备上 /vendor 是 dm-4 ext4 直挂，没有 dm-verity 设备层；
#   androidboot.verifiedbootstate=orange。实测改 vendor 内容不影响启动。
#
# SELinux 为什么不用改 vendor 策略：
#   官方 vendor_sepolicy.cil 是已编译文本且设备上没有 precompiled_sepolicy，
#   init 启动时解析各分区 .cil。我们的域定义在 plat 策略里
#   (system/sepolicy/private/native_voice_service.te → /system/etc/selinux/
#    plat_sepolicy.cil)，file_contexts 也在 plat_file_contexts 里，
#   所以注入的文件在开机 restorecon 时能拿到正确标签。
#
# 用法: ./inject-vendor.sh [输出路径]
set -eu

OFFICIAL=~/lineage/official/imgs/vendor.img
STAGE=~/lineage/source/out/target/product/venus/vendor
MODEL_SRC=~/lineage/source/vendor/music/prebuilt/model/vosk-model-small-cn
OUT=${1:-~/lineage/deliverables/music/vendor_mod.img}

[ -f "$OFFICIAL" ] || { echo "!! 缺官方 vendor.img: $OFFICIAL"; exit 1; }
[ -f "$STAGE/bin/native_voice_service" ] || { echo "!! 缺 native_voice_service，先 m native_voice_service"; exit 1; }
[ -f "$STAGE/lib64/libvosk.so" ] || { echo "!! 缺 libvosk.so"; exit 1; }
[ -d "$MODEL_SRC" ] || { echo "!! 缺模型目录: $MODEL_SRC"; exit 1; }

echo "== 1. 以官方镜像为基底 =="
cp -f "$OFFICIAL" "$OUT"
echo "   基底: $(stat -c%s "$OUT") 字节"

echo "== 2. 检查空闲空间 =="
FREE_B=$(dumpe2fs -h "$OUT" 2>/dev/null | awk '/Free blocks/{print $3}')
BLK=$(dumpe2fs -h "$OUT" 2>/dev/null | awk '/Block size/{print $3}')
NEED_B=$(( $(du -sb "$MODEL_SRC" | cut -f1) + $(stat -c%s "$STAGE/lib64/libvosk.so") + $(stat -c%s "$STAGE/bin/native_voice_service") ))
echo "   空闲 $((FREE_B*BLK/1024/1024)) MiB / 需要 $((NEED_B/1024/1024)) MiB"
[ $((FREE_B*BLK)) -gt $((NEED_B*11/10)) ] || { echo "!! 空间不足(需留 10% 余量)"; exit 1; }

echo "== 3. 挂载并注入 =="
MNT=$(mktemp -d)
sudo mount -o loop "$OUT" "$MNT"
trap 'sudo umount "$MNT" 2>/dev/null; rmdir "$MNT" 2>/dev/null' EXIT

sudo install -D -m 0755 -o root -g root "$STAGE/bin/native_voice_service" "$MNT/bin/native_voice_service"
sudo install -D -m 0644 -o root -g root "$STAGE/lib64/libvosk.so"      "$MNT/lib64/libvosk.so"
sudo install -D -m 0644 -o root -g root \
     ~/lineage/source/vendor/music/hal/native_voice_service.rc \
     "$MNT/etc/init/native_voice_service.rc"

sudo mkdir -p "$MNT/etc/vosk-model-small-cn"
sudo cp -a "$MODEL_SRC/." "$MNT/etc/vosk-model-small-cn/"
sudo chown -R root:root "$MNT/etc/vosk-model-small-cn"
sudo chmod -R u=rwX,go=rX "$MNT/etc/vosk-model-small-cn"

echo "== 4. 校验注入结果 =="
ls -l "$MNT/bin/native_voice_service" "$MNT/lib64/libvosk.so" "$MNT/etc/init/native_voice_service.rc"
echo "   模型文件数: $(find "$MNT/etc/vosk-model-small-cn" -type f | wc -l)"
du -sh "$MNT/etc/vosk-model-small-cn"

sudo umount "$MNT"; rmdir "$MNT"; trap - EXIT

echo "== 5. 产物 =="
echo "   $OUT  $(stat -c%s "$OUT") 字节"
echo "   sha256: $(sha256sum "$OUT" | cut -d' ' -f1)"
echo "INJECT_OK"
