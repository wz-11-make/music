# prebuilt.mk —— 把 Vosk 模型目录整棵拷进 vendor 分区
#
# 目标路径与 VoskSpeechRecognizer.cpp:19 里写死的
#   mModelPath = "/vendor/etc/vosk-model-small-cn"
# 严格对应，改动任一侧都要同步改另一侧。
#
# find-copy-subdir-files 定义见 build/make/core/product_config.mk:76
#   $(call find-copy-subdir-files,<pattern>,<src 相对源码根>,<dst 绝对路径>)
# 模型目录文件较多，用这个宏避免手写几十条 PRODUCT_COPY_FILES。

PRODUCT_COPY_FILES += \
    $(call find-copy-subdir-files,*,vendor/music/prebuilt/model/vosk-model-small-cn,$(TARGET_COPY_OUT_VENDOR)/etc/vosk-model-small-cn)
