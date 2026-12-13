package com.android.systemmusic.signer;

import java.io.*;
import java.nio.*;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * 在已签名的 APK 签名块中注入自定义 Block。
 *
 * 方式：在 APK Signing Block 的 size+magic 标记之前插入一个自定义 block entry。
 * 不破坏 V2/V3 签名（签名覆盖的是 APK 内容部分，不含 Signing Block 本身）。
 *
 * APK Signing Block 结构：
 *   [block entry] [block entry] ... [total size: 8B] [magic: 64 61 6C...]
 *
 * 用法：
 *   java SignBlockInjector unsigned.apk signed.apk output.apk
 */
public class SignBlockInjector {

    /** 自定义 Block ID: 0x504D5953 = "PMYS" (Platform My System) */
    private static final long CUSTOM_BLOCK_ID = 0x504D5953L;

    /** APK Signing Block magic */
    private static final byte[] APK_SIG_BLOCK_MAGIC = {
        0x41, 0x50, 0x4B, 0x20, 0x53, 0x69, 0x67, 0x20,
        0x42, 0x6C, 0x6F, 0x63, 0x6B, 0x20, 0x34, 0x32
    };

    public static void inject(String inputApk, String outputApk, byte[] blockData) throws Exception {
        byte[] apkData;
        try (FileChannel fc = FileChannel.open(new File(inputApk).toPath())) {
            ByteBuffer buf = ByteBuffer.allocate((int) fc.size());
            fc.read(buf);
            apkData = buf.array();
        }

        // ① 找 APK Signing Block magic
        long idx = findMagic(apkData);
        if (idx < 0) {
            throw new RuntimeException("APK Signing Block magic not found — APK not V2/V3 signed?");
        }
        System.out.println("Found APK Signing Block magic at byte: " + idx);

        // ② 读 size 字段（magic 前的 8 字节）
        long size = bytesToLongLE(apkData, idx - 8);
        System.out.println("Current block size: " + size + " bytes");

        // ③ 构建自定义 block entry（APK Signing Block 标准格式）
        // entry = [size:8B LE] [id:4B uint32] [data:N B]
        byte[] entry = buildBlockEntry(CUSTOM_BLOCK_ID, blockData);

        // ④ 找 header_size 位置（AOSP: headerPos = centralDirOffset - size - 8）
        long oldCdOffset = findCentralDirOffset(apkData);
        long headerPos = oldCdOffset - size - 8;
        long entriesStart = headerPos + 8;  // entries 起始位置
        System.out.println("Header size at byte: " + headerPos + ", entries start at: " + entriesStart);

        long newSize = size + entry.length;

        // ⑤ 在 entries 开头插入自定义 entry（避免被 sliceFromTo(8, cap-24) 切掉）
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        // header + 之前的所有内容
        bos.write(apkData, 0, (int) entriesStart);
        // 自定义 entry（作为第一个 entry）
        bos.write(entry);
        // 旧 entries + footer_size + magic + CD + EOCD
        bos.write(apkData, (int) entriesStart, apkData.length - (int) entriesStart);
        byte[] result = bos.toByteArray();

        // ⑥ 更新 header_size（位置不变）
        longToBytesLE(newSize, result, (int) headerPos);
        // ⑦ 更新 footer_size（后移了 entry.length 字节）
        long footerPos = (idx - 8) + entry.length;
        longToBytesLE(newSize, result, (int) footerPos);
        // ⑧ 更新 EOCD 中的 Central Directory 偏移量
        updateAndGetEocdOffset(result, entry.length);

        // ⑤ 写输出文件
        try (FileOutputStream fos = new FileOutputStream(outputApk)) {
            fos.write(result);
        }
        System.out.println("Injected custom block " + idToString(CUSTOM_BLOCK_ID)
                + " (" + blockData.length + " bytes)");
        System.out.println("Output: " + outputApk);
    }

    // ================================================================
    // 工具方法
    // ================================================================

    private static long findMagic(byte[] data) {
        for (int i = 0; i < data.length - APK_SIG_BLOCK_MAGIC.length; i++) {
            if (arrayEquals(data, i, APK_SIG_BLOCK_MAGIC)) {
                return i;
            }
        }
        return -1;
    }

    private static boolean arrayEquals(byte[] data, int offset, byte[] pattern) {
        for (int i = 0; i < pattern.length; i++) {
            if (data[offset + i] != pattern[i]) return false;
        }
        return true;
    }

    private static byte[] buildBlockEntry(long id, byte[] data) {
        // size(8B LE) + id(4B uint32) + data(N B)
        // size = id(4B) + data.length, 符合 APK Signing Block 标准格式
        int size = 4 + data.length;
        ByteBuffer buf = ByteBuffer.allocate(8 + size).order(ByteOrder.LITTLE_ENDIAN);
        buf.putLong(size);
        buf.putInt((int) id);
        buf.put(data);
        return buf.array();
    }

    private static long bytesToLongLE(byte[] data, long offset) {
        long value = 0;
        for (int i = 7; i >= 0; i--) {
            value = (value << 8) | (data[(int) offset + i] & 0xFF);
        }
        return value;
    }

    private static long findCentralDirOffset(byte[] data) {
        int sig = 0x06054b50;
        for (int i = data.length - 22; i >= 0 && i >= data.length - 22 - 65535; i--) {
            if ((data[i] & 0xFF) == (sig & 0xFF)
                && (data[i+1] & 0xFF) == ((sig >> 8) & 0xFF)
                && (data[i+2] & 0xFF) == ((sig >> 16) & 0xFF)
                && (data[i+3] & 0xFF) == ((sig >> 24) & 0xFF)) {
                int cdOffsetPos = i + 16;
                return (data[cdOffsetPos] & 0xFF)
                    | ((data[cdOffsetPos + 1] & 0xFF) << 8)
                    | ((data[cdOffsetPos + 2] & 0xFF) << 16)
                    | ((data[cdOffsetPos + 3] & 0xFF) << 24);
            }
        }
        throw new RuntimeException("EOCD not found");
    }

    private static long updateAndGetEocdOffset(byte[] data, int shift) {
        int sig = 0x06054b50;
        for (int i = data.length - 22; i >= 0 && i >= data.length - 22 - 65535; i--) {
            if ((data[i] & 0xFF) == (sig & 0xFF)
                && (data[i+1] & 0xFF) == ((sig >> 8) & 0xFF)
                && (data[i+2] & 0xFF) == ((sig >> 16) & 0xFF)
                && (data[i+3] & 0xFF) == ((sig >> 24) & 0xFF)) {
                int cdOffsetPos = i + 16;
                long oldOffset = (data[cdOffsetPos] & 0xFF)
                    | ((data[cdOffsetPos + 1] & 0xFF) << 8)
                    | ((data[cdOffsetPos + 2] & 0xFF) << 16)
                    | ((data[cdOffsetPos + 3] & 0xFF) << 24);
                long newOffset = (oldOffset & 0xFFFFFFFFL) + shift;
                System.out.println("EOCD found at byte: " + i + ", old CD offset: " + oldOffset + ", new: " + newOffset);
                data[cdOffsetPos]     = (byte) (newOffset & 0xFF);
                data[cdOffsetPos + 1] = (byte) ((newOffset >> 8) & 0xFF);
                data[cdOffsetPos + 2] = (byte) ((newOffset >> 16) & 0xFF);
                data[cdOffsetPos + 3] = (byte) ((newOffset >> 24) & 0xFF);
                return newOffset;
            }
        }
        throw new RuntimeException("EOCD not found in result APK");
    }

    private static void longToBytesLE(long value, byte[] data, int offset) {
        for (int i = 0; i < 8; i++) {
            data[offset + i] = (byte) (value & 0xFF);
            value >>= 8;
        }
    }

    private static String idToString(long id) {
        byte[] b = new byte[4];
        b[0] = (byte) ((id >> 24) & 0xFF);
        b[1] = (byte) ((id >> 16) & 0xFF);
        b[2] = (byte) ((id >> 8) & 0xFF);
        b[3] = (byte) (id & 0xFF);
        return "0x" + String.format("%08X", id & 0xFFFFFFFFL) + " (" + new String(b, StandardCharsets.US_ASCII) + ")";
    }

    // ================================================================
    // 命令行入口
    // ================================================================

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.out.println("Usage: java SignBlockInjector <signed.apk> <output.apk> [blockContent]");
            System.out.println("  Default block content: SYSM (ASCII)");
            System.exit(1);
        }

        byte[] blockData = args.length >= 3
                ? args[2].getBytes(StandardCharsets.UTF_8)
                : "SYSM".getBytes(StandardCharsets.UTF_8);

        inject(args[0], args[1], blockData);
    }
}
