package com.android.server.voice;

import android.content.Context;
import android.util.Log;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * 语音命令执行器 —— 模糊匹配语音文本，构建指令 JSON
 *
 * 匹配策略:
 *   1. 过滤填充词（帮我、请、我要...）
 *   2. 基于关键词覆盖率的打分机制
 *   3. 最高分且超过阈值才命中
 */
public class VoiceCommandExecutor {

    private static final String TAG = "VoiceCommandExecutor";
    private static final double MIN_CONFIDENCE = 0.5;

    private static final String[] FILLER_WORDS = {
        "帮我", "请", "我要", "我想", "来", "一下", "一个", "给我",
        "麻烦", "能不能", "可以", "帮忙", "现在", "马上"
    };

    private final Context mContext;

    // ================================================================
    // 指令定义: 每个 action 有多组关键词 + 反馈语
    // ================================================================

    private static class CommandDef {
        final String action;
        final String[] keywords;      // 任意命中一组
        final String feedback;
        final boolean needsParam;     // 是否需要提取数字参数

        CommandDef(String action, String[] keywords, String feedback, boolean needsParam) {
            this.action = action;
            this.keywords = keywords;
            this.feedback = feedback;
            this.needsParam = needsParam;
        }
    }

    // ★ 高优先级指令（先匹配，防止短关键词劫持）
    private static final CommandDef[] PRIORITY_COMMANDS = {
        // 查询（含"多少/几"关键词的优先匹配）
        new CommandDef("battery",       new String[]{"电量", "还剩多少电", "电池还有多少", "电池电量", "电还有多少"}, null, false),
        new CommandDef("time",          new String[]{"几点了", "现在几点", "几点钟", "当前时间", "什么时间"}, null, false),
        new CommandDef("music_status",  new String[]{"在放什么", "什么歌", "在播什么", "当前歌曲", "放的是什么", "现在在唱什么", "播的什么歌"}, null, false),
        new CommandDef("volume_status", new String[]{"音量多少", "音量多大", "声音多大", "音量几", "音量是多少", "当前音量"}, null, false),
        new CommandDef("brightness_status", new String[]{"亮度多少", "亮度几", "亮度是多少", "屏幕多亮"}, null, false),
    };

    private static final CommandDef[] COMMANDS = {
        // 音乐
        new CommandDef("music_play",    new String[]{"播放", "放音乐", "继续放", "开始播放", "播歌", "放歌", "播音乐"}, "好的，播放音乐", false),
        new CommandDef("music_pause",   new String[]{"暂停", "停一下", "别放了", "先停", "停下", "不要放", "别播了"}, "已暂停", false),
        new CommandDef("music_next",    new String[]{"下一首", "切歌", "换一首", "跳过", "不想听这首", "换歌", "下一曲"}, "下一首", false),
        new CommandDef("music_prev",    new String[]{"上一首", "前一首", "上一曲", "回上一首", "听上一首", "刚才那首"}, "上一首", false),
        new CommandDef("music_stop",    new String[]{"停止播放", "关闭音乐", "不听了", "关掉音乐", "停止音乐", "关音乐", "关掉歌", "别唱了"}, "已停止", false),
        new CommandDef("music_radio",   new String[]{"收音机", "电台", "广播", "调频"}, "打开收音机", false),
        // 音量
        new CommandDef("volume_up",     new String[]{"音量增大", "声音大点", "大声点", "调大音量", "响一点", "音量加", "加点声音", "大点声", "声音调大"}, "音量增大", false),
        new CommandDef("volume_down",   new String[]{"音量减小", "声音小点", "小声点", "调小音量", "轻一点", "音量减", "减点声音", "小点声", "声音调小"}, "音量减小", false),
        new CommandDef("volume_set",    new String[]{"音量调到", "声音调到", "音量设为", "设置音量", "音量", "声音"}, "音量调整", true),
        new CommandDef("volume_mute",   new String[]{"静音", "关声音", "别出声", "消音", "禁音"}, "已静音", false),
        new CommandDef("volume_unmute", new String[]{"取消静音", "开声音", "解除静音", "有声音", "恢复声音"}, "已取消静音", false),
        // 亮度
        new CommandDef("brightness_up",  new String[]{"亮度增大", "亮一点", "调亮点", "太暗了", "加亮度", "屏幕调亮", "屏幕亮点", "调亮一点"}, "亮度增大", false),
        new CommandDef("brightness_down",new String[]{"亮度减小", "暗一点", "调暗点", "太亮了", "减亮度", "屏幕调暗", "屏幕暗点", "调暗一点"}, "亮度减小", false),
        new CommandDef("brightness_set", new String[]{"亮度调到", "亮度设为", "设置亮度", "亮度"}, "亮度调整", true),
        new CommandDef("brightness_auto",new String[]{"自动亮度", "亮度自动"}, "自动亮度已开启", false),
        // 无线
        new CommandDef("wifi_on",       new String[]{"打开WIFI", "开WIFI", "开启WIFI", "打开无线", "连接WIFI", "WIFI开"}, "WiFi已开启", false),
        new CommandDef("wifi_off",      new String[]{"关闭WIFI", "关WIFI", "断开WIFI", "WIFI关", "关掉WIFI"}, "WiFi已关闭", false),
        new CommandDef("bluetooth_on",  new String[]{"打开蓝牙", "开蓝牙", "开启蓝牙", "连接蓝牙"}, "蓝牙已开启", false),
        new CommandDef("bluetooth_off", new String[]{"关闭蓝牙", "关蓝牙", "断开蓝牙", "关掉蓝牙"}, "蓝牙已关闭", false),
        // 系统
        new CommandDef("screenshot",    new String[]{"截图", "截屏", "屏幕截图", "手机截图"}, "已截图", false),
        new CommandDef("sleep",         new String[]{"睡眠", "休眠", "待机", "锁屏", "关屏幕", "进入休眠"}, "进入睡眠", false),
        new CommandDef("shutdown",      new String[]{"关机", "关闭手机", "关闭系统", "关掉手机", "手机关机"}, "正在关机", false),
        new CommandDef("reboot",        new String[]{"重启", "重新启动", "重启手机", "重新开机", "手机重启"}, "正在重启", false),
        // 导航
        new CommandDef("open_music",    new String[]{"打开音乐", "播放器", "音乐界面", "音乐页面", "打开播放器"}, "已打开音乐", false),
        new CommandDef("open_settings", new String[]{"打开设置", "设置页面", "系统设置", "打开系统设置"}, "已打开设置", false),
        new CommandDef("open_video",    new String[]{"打开视频", "视频页面", "打开MV"}, "已打开视频", false),
    };

    // ================================================================

    public VoiceCommandExecutor(Context context) {
        mContext = context;
    }

    /**
     * 模糊匹配语音文本，返回 JSON
     */
    public String execute(String voiceText) {
        if (voiceText == null || voiceText.isEmpty()) {
            return result(-1, "empty", "", "没有听到指令");
        }

        // 1. 预处理
        String text = voiceText.trim().replaceAll("\\s+", "");
        text = stripFillers(text);
        Log.i(TAG, "Voice text after strip: " + text);

        if (text.isEmpty()) {
            return result(-1, "empty", voiceText, "没有听到有效的指令");
        }

        // 2. 打分匹配 —— 先查高优先级（查询类），后查普通指令
        double bestScore = 0;
        CommandDef bestCmd = null;

        // 优先匹配查询类（"几点了"、"电量多少"等）
        for (CommandDef cmd : PRIORITY_COMMANDS) {
            double score = matchScore(text, cmd);
            if (score > bestScore) {
                bestScore = score;
                bestCmd = cmd;
            }
        }

        // 普通指令匹配
        for (CommandDef cmd : COMMANDS) {
            double score = matchScore(text, cmd);
            if (score > bestScore) {
                bestScore = score;
                bestCmd = cmd;
            }
        }

        Log.i(TAG, "Best match: " + (bestCmd != null ? bestCmd.action : "null")
                + " score=" + String.format("%.2f", bestScore));

        // 3. 阈值判断
        if (bestCmd == null || bestScore < MIN_CONFIDENCE) {
            return result(-1, "unknown", text, "抱歉，没有听懂");
        }

        // 4. 构建 JSON
        try {
            JSONObject cmd = new JSONObject();
            cmd.put("action", bestCmd.action);

            String detail = "";
            if (bestCmd.needsParam) {
                detail = extractParam(text, bestCmd.action);
            }
            if (detail == null) detail = "";
            cmd.put("detail", detail);

            return result(0, bestCmd.action, cmd.toString(), bestCmd.feedback);
        } catch (Exception e) {
            Log.e(TAG, "Build command failed", e);
            return result(-2, bestCmd.action, e.getMessage(), "执行出错");
        }
    }

    // ================================================================
    // 打分核心
    // ================================================================

    /**
     * 计算文本对某条指令的匹配度 [0.0 ~ 1.0]
     */
    private double matchScore(String text, CommandDef cmd) {
        double best = 0;
        for (String kw : cmd.keywords) {
            double s = keywordScore(text, kw);
            if (s > best) best = s;
        }
        // needsParam 的指令，文本含数字额外加分
        if (cmd.needsParam && hasNumber(text)) {
            best = Math.min(1.0, best + 0.05);
        }
        return best;
    }

    /**
     * 单个关键词对文本的匹配分
     */
    private double keywordScore(String text, String keyword) {
        if (text.contains(keyword)) {
            // 完整包含: 基础分 + 匹配长度占比加分
            double base = 0.7;
            double ratio = (double) keyword.length() / text.length();
            return Math.min(1.0, base + ratio * 0.3);
        }

        // 子串部分匹配（编辑距离）
        return partialMatch(text, keyword);
    }

    /**
     * 子串级模糊匹配: 用滑动窗口 + 编辑距离
     */
    private double partialMatch(String text, String keyword) {
        if (keyword.length() <= 2) return 0; // 太短不模糊

        int kwLen = keyword.length();
        double best = 0;

        // 取 text 中长度接近 kwLen 的所有子串
        for (int len = kwLen - 1; len <= kwLen + 2 && len <= text.length(); len++) {
            for (int start = 0; start + len <= text.length(); start++) {
                String sub = text.substring(start, start + len);
                double sim = similarity(sub, keyword);
                if (sim > best) best = sim;
            }
        }

        // 模糊匹配需要更高阈值
        return best > 0.55 ? best * 0.85 : 0;
    }

    /**
     * 编辑距离相似度 (Levenshtein)
     * 返回 [0.0 ~ 1.0], 1 = 完全相同
     */
    private double similarity(String a, String b) {
        int m = a.length(), n = b.length();
        int[][] dp = new int[m + 1][n + 1];

        for (int i = 0; i <= m; i++) dp[i][0] = i;
        for (int j = 0; j <= n; j++) dp[0][j] = j;

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                dp[i][j] = Math.min(Math.min(
                    dp[i - 1][j] + 1,
                    dp[i][j - 1] + 1),
                    dp[i - 1][j - 1] + cost
                );
            }
        }

        int maxLen = Math.max(m, n);
        if (maxLen == 0) return 1.0;
        return 1.0 - (double) dp[m][n] / maxLen;
    }

    // ================================================================
    // 文本预处理
    // ================================================================

    /**
     * 去掉填充词。如 "帮我播放音乐" → "播放音乐"
     */
    private String stripFillers(String text) {
        for (String filler : FILLER_WORDS) {
            text = text.replace(filler, "");
        }
        return text;
    }

    private boolean hasNumber(String text) {
        return text.matches(".*\\d+.*") || text.contains("百分之")
            || text.contains("一半") || text.contains("最大") || text.contains("最小");
    }

    /**
     * 从文本中提取数字参数，优先数字，其次中文描述
     */
    private String extractParam(String text, String action) {
        // 中文数字 → 阿拉伯
        String normalized = text
            .replace("百分之", "")
            .replace("一", "1").replace("二", "2").replace("三", "3")
            .replace("四", "4").replace("五", "5").replace("六", "6")
            .replace("七", "7").replace("八", "8").replace("九", "9")
            .replace("十", "10").replace("零", "0")
            .replace("一半", "50").replace("最大", "100").replace("最小", "0");

        // 提取连续数字
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\d+")
            .matcher(normalized);
        if (m.find()) {
            int val = Integer.parseInt(m.group());
            if (val >= 0 && val <= 100) return String.valueOf(val);
        }

        return "";
    }

    // ================================================================
    // 工具
    // ================================================================

    public String extractFeedbackText(String jsonResult) {
        try {
            return new JSONObject(jsonResult).optString("feedback", "");
        } catch (Exception e) {
            return "";
        }
    }

    private static String result(int code, String action, String detail, String feedback) {
        try {
            JSONObject json = new JSONObject();
            json.put("code", code);
            json.put("action", action);
            json.put("detail", detail);
            json.put("feedback", feedback);
            return json.toString();
        } catch (Exception e) {
            return "{\"code\":" + code + ",\"action\":\"" + action + "\",\"detail\":\"\",\"feedback\":\"\"}";
        }
    }
}
