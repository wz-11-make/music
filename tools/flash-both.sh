#!/bin/bash
# flash-both.sh —— 一次进 fastbootd，刷 system + vendor 两个分区
#
# 为什么写这个（每条都是踩出来的）：
# 1) 动态分区设备：system/vendor 都是 super 里的逻辑分区，必须在 fastbootd 里刷
#    （bootloader 里 fastboot flash system 会报 OKAY 但写的是不存在的 _a 槽）
# 2) 设备从 _b 启动，必须确认输出是 Writing 'system_b' / 'vendor_b'
# 3) GB 级传输 USB 约 50% 概率掉线，同一镜像重试是常态，所以每个分区最多试 4 次
# 4) 不要相信 OKAY —— 刷完用 verify-music.sh 证明内容真的变了
set -u
V=/home/wangzhi/lineage/source/out/target/product/venus
SYS="$V/system.img"
VEN="$V/vendor.img"

for f in "$SYS" "$VEN"; do
    [ -f "$f" ] || { echo "!! 缺镜像 $f"; exit 1; }
done
echo "== 待刷镜像 =="
ls -l "$SYS" "$VEN"

echo "== 1. 进 fastbootd =="
adb devices | grep -qw device || { echo "!! 没有 adb 设备"; exit 1; }
adb reboot fastboot || { echo "!! reboot fastboot 失败"; exit 1; }
sleep 8
for i in $(seq 1 40); do
    st=$(fastboot getvar is-userspace 2>&1 | grep -o 'yes' | head -1)
    [ "$st" = "yes" ] && { echo "   fastbootd 就绪"; break; }
    sleep 2
    [ "$i" = "40" ] && { echo "!! 等不到 fastbootd: $(fastboot devices)"; exit 1; }
done
fastboot devices

flash_one() {
    local part="$1" img="$2" want="${1}_b"
    for i in 1 2 3 4; do
        echo "-- $part 第 $i 次 --"
        fastboot flash "$part" "$img" 2>&1 | tee "/tmp/flash_$part.$i.log" | grep -E "Writing|Sending|Finished|FAILED|error" | tail -3
        if grep -q "Writing '${want}'" "/tmp/flash_$part.$i.log" \
           && ! grep -qiE "FAILED|error reading|Write to device failed" "/tmp/flash_$part.$i.log"; then
            echo "   ✅ 写入 ${want}"
            return 0
        fi
        echo "   失败,重试"; sleep 3
    done
    return 1
}

echo "== 2. 刷 system =="
flash_one system "$SYS" || { echo "!! system 刷失败"; exit 1; }
echo "== 3. 刷 vendor =="
flash_one vendor "$VEN" || { echo "!! vendor 刷失败"; exit 1; }

echo "== 4. 重启 =="
fastboot reboot
sleep 30
for i in $(seq 1 60); do
    b=$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')
    [ "$b" = "1" ] && { echo "   开机完成"; break; }
    sleep 3
done
echo "sys.boot_completed=$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')"
