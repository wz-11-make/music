// bootlog —— 把启动现场落到未加密的 /metadata（recovery 可读）
//
// 两条通道，各自解决一个坑：
//   1) kmsg 快照：周期 READ_ALL 内核环形缓冲 → /metadata/bootlog.txt
//      含 init 全部输出、HAL 启动失败、avc denied。
//   2) logcat 快照：用 liblog 的 reader API 读 logd → /metadata/logcat.txt
//      Java 层崩溃栈(FATAL EXCEPTION)只在这里有，内核日志没有。
//
// 为什么不能用 ro.logd.kernel=true 把 logcat 镜像进内核日志：
//   实测过，会成功但没用 —— log_buf_len 只有 256K，音频/摄像头驱动刷屏
//   瞬间把缓冲冲爆，快照只剩最后一两秒，Java 栈全被挤掉。
//
// 为什么用 liblog reader 而不是 exec /system/bin/logcat：
//   从 native_voice 域执行 system_file 需要额外权限且易踩 neverallow；
//   直接 socket 读(权限 unix_socket_connect(native_voice, logdr, logd))更干净。
#include <errno.h>
#include <fcntl.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <time.h>
#include <unistd.h>
#include <sys/klog.h>
#include <log/log_read.h>

#define KMSG_OUT "/metadata/bootlog.txt"
#define LOG_OUT  "/metadata/logcat.txt"
#define BUFSZ    (256 * 1024)

static void kmsg_snapshot(char *buf) {
    int n = klogctl(3 /* READ_ALL: 只读不消费 */, buf, BUFSZ);
    if (n <= 0) return;
    int fd = open(KMSG_OUT, O_WRONLY | O_CREAT | O_TRUNC, 0644);
    if (fd < 0) return;
    struct timespec ts; clock_gettime(CLOCK_MONOTONIC, &ts);
    char hdr[128];
    int hl = snprintf(hdr, sizeof(hdr), "### kmsg snapshot, uptime=%ld.%03lds, %d bytes\n",
                      (long)ts.tv_sec, ts.tv_nsec / 1000000, n);
    if (hl > 0) { ssize_t r = write(fd, hdr, (size_t)hl); (void)r; }
    ssize_t off = 0;
    while (off < n) { ssize_t w = write(fd, buf + off, (size_t)(n - off)); if (w <= 0) break; off += w; }
    fsync(fd); close(fd);
}

// 把某个 log buffer 的最近 tail 条写到 fd
// 注意：本文件用 C 编译，log_msg 的 msg()/len() 是 __cplusplus 才有的方法，
// 所以这里直接按字段拼（entry.hdr_size 之后就是正文）。
static void dump_one(int fd, log_id_t id, unsigned int tail) {
    struct logger_list *list =
        android_logger_list_open(id, ANDROID_LOG_NONBLOCK, tail, 0);
    if (!list) return;
    struct log_msg m;
    for (;;) {
        int r = android_logger_list_read(list, &m);
        if (r <= 0) break;
        unsigned short hdr = m.entry.hdr_size;
        unsigned short len = m.entry.len;
        if (len == 0 || hdr >= sizeof(m)) continue;
        const char *p = (const char *)m.buf + hdr;
        ssize_t wr = write(fd, p, (size_t)len); (void)wr;
        if (len == 0 || p[len - 1] != '\n') { wr = write(fd, "\n", 1); (void)wr; }
    }
    android_logger_list_free(list);
}

static void logcat_snapshot(void) {
    int fd = open(LOG_OUT, O_WRONLY | O_CREAT | O_TRUNC, 0644);
    if (fd < 0) return;
    struct timespec ts; clock_gettime(CLOCK_MONOTONIC, &ts);
    char hdr[128];
    int hl = snprintf(hdr, sizeof(hdr), "### logcat snapshot, uptime=%ld.%03lds\n",
                      (long)ts.tv_sec, ts.tv_nsec / 1000000);
    if (hl > 0) { ssize_t r = write(fd, hdr, (size_t)hl); (void)r; }
    // CRASH 优先：Java FATAL EXCEPTION / native 崩溃标记都在这里
    dump_one(fd, LOG_ID_CRASH, 512);
    dump_one(fd, LOG_ID_SYSTEM, 3000);
    dump_one(fd, LOG_ID_MAIN, 3000);
    fsync(fd); close(fd);
}

int main(void) {
    char *buf = (char *)malloc(BUFSZ);
    if (!buf) return 1;
    for (;;) {
        kmsg_snapshot(buf);
        logcat_snapshot();
        sleep(5);
    }
    return 0;
}
