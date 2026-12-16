# SystemMusic2 —— 系统音乐播放器 + 语音控制
#
# ★ 本机 vendor 分区只能使用官方闭源镜像（从源码重建的 vendor.img 一刷就起不来）。
#   因此本模块的 vendor 侧组件（native_voice_service / libvosk / Vosk 模型）
#   不通过 vendorimage 分发，而是由 deliverables/music/inject-vendor.sh
#   注入进官方 vendor.img。PRODUCT_PACKAGES 里保留它们只是为了
#   让 soong 产出可用的二进制/库到 out/target/product/venus/vendor/。
#
#   只刷 system.img（+ 注入后的 vendor.img），永远不要 m vendorimage。

PRODUCT_PACKAGES += \
    native_voice_service \
    bootlog \
    SystemMusic

# SystemMusic 的 privapp 权限白名单。
# 不装这个 → system_server 在 PermissionManagerService.systemReady() 抛
# IllegalStateException（REBOOT / SCHEDULE_EXACT_ALARM 不在白名单）→ 崩溃循环。
PRODUCT_COPY_FILES += \
    vendor/music/app/privapp-permissions-systemmusic.xml:$(TARGET_COPY_OUT_SYSTEM)/etc/permissions/privapp-permissions-systemmusic.xml
