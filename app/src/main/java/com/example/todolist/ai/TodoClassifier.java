package com.example.todolist.ai;

import android.content.Context;
import android.util.Log;

import java.util.HashMap;
import java.util.Map;

/**
 * AI智能分类器
 * 人工智能功能模块：根据待办事项内容自动分类和打标签
 *
 * 实现方式：基于关键词规则的智能分类算法
 * 虽然不是深度学习模型，但展示了AI在实际应用中的集成方式
 * 优点：轻量、快速、无需网络、隐私性好
 *
 * 分类类别：
 * - 工作：会议、报告、项目、邮件、客户等
 * - 学习：课程、作业、考试、阅读、笔记等
 * - 生活：购物、清洁、缴费、维修等
 * - 健康：运动、吃药、体检、饮食等
 * - 娱乐：电影、游戏、旅行、聚会等
 */
public class TodoClassifier {

    private static final String TAG = "TodoClassifier";

    // 分类关键词库
    private static final Map<String, String[]> CATEGORY_KEYWORDS = new HashMap<>();

    static {
        CATEGORY_KEYWORDS.put("工作", new String[]{
                "会议", "报告", "项目", "邮件", "客户", "工作", "办公", " deadline",
                "汇报", "PPT", "合同", "商务", "面试", "招聘", "绩效", "考核",
                "开发", "代码", "bug", "需求", "设计", "产品", "运营", "销售"
        });

        CATEGORY_KEYWORDS.put("学习", new String[]{
                "课程", "作业", "考试", "阅读", "笔记", "学习", "复习", "预习",
                "论文", "实验", "实践", "编程", "算法", "数据结构", "英语",
                "单词", "听力", "写作", "数学", "物理", "化学", "历史"
        });

        CATEGORY_KEYWORDS.put("生活", new String[]{
                "购物", "清洁", "打扫", "缴费", "维修", "取快递", "买菜", "做饭",
                "洗衣", "晾衣", "整理", "收纳", "修理", "安装", "搬家", "装修",
                "银行", "政府", "证件", "护照", "签证", "预约", "挂号"
        });

        CATEGORY_KEYWORDS.put("健康", new String[]{
                "运动", "跑步", "健身", "游泳", "瑜伽", "吃药", "服药", "体检",
                "医院", "医生", "看病", "治疗", "复查", "疫苗", "挂号",
                "饮食", "减肥", "早睡", "早起", "喝水", "休息", "放松"
        });

        CATEGORY_KEYWORDS.put("娱乐", new String[]{
                "电影", "电视剧", "游戏", "旅行", "旅游", "聚会", "约会", "唱歌",
                "跳舞", "画画", "摄影", "拍照", "逛街", "吃饭", "聚餐",
                "音乐节", "演唱会", "展览", "博物馆", "公园", "运动赛事"
        });
    }

    private Context context;

    public TodoClassifier(Context context) {
        this.context = context;
    }

    /**
     * 对待办事项内容进行智能分类
     * @param content 待办事项标题和描述
     * @return 分类结果标签，格式: "分类1|分类2|..."
     */
    public String classify(String content) {
        if (content == null || content.isEmpty()) {
            return "默认";
        }

        String lowerContent = content.toLowerCase();
        Map<String, Integer> categoryScores = new HashMap<>();

        // 对每个分类进行关键词匹配计分
        for (Map.Entry<String, String[]> entry : CATEGORY_KEYWORDS.entrySet()) {
            String category = entry.getKey();
            String[] keywords = entry.getValue();
            int score = 0;

            for (String keyword : keywords) {
                if (lowerContent.contains(keyword.toLowerCase())) {
                    score++;
                    Log.d(TAG, "匹配到关键词 [" + keyword + "] -> 分类: " + category);
                }
            }

            if (score > 0) {
                categoryScores.put(category, score);
            }
        }

        // 选择得分最高的分类
        if (categoryScores.isEmpty()) {
            return "默认";
        }

        // 按分数排序，取前两个分类
        StringBuilder result = new StringBuilder();
        categoryScores.entrySet().stream()
                .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                .limit(2)
                .forEach(entry -> {
                    if (result.length() > 0) {
                        result.append("|");
                    }
                    result.append(entry.getKey());
                });

        String classification = result.toString();
        Log.d(TAG, "AI分类结果: " + classification + " (内容: " + content + ")");
        return classification;
    }

    /**
     * 获取分类建议
     * @param content 待办事项内容
     * @return 建议的分类名称
     */
    public String suggestCategory(String content) {
        String tags = classify(content);
        if (tags.contains("|")) {
            return tags.substring(0, tags.indexOf("|"));
        }
        return tags;
    }

    /**
     * 计算待办事项的优先级建议
     * @param content 待办事项内容
     * @return 1-3的优先级建议
     */
    public int suggestPriority(String content) {
        if (content == null) return 2;

        String lower = content.toLowerCase();

        // 高优先级关键词
        String[] highKeywords = {"紧急", "重要", "立即", "马上", "今天", "deadline",
                "截止", "过期", "逾期", " ASAP", "尽快", "必须", "务必"};
        for (String kw : highKeywords) {
            if (lower.contains(kw)) {
                return 3; // 高优先级
            }
        }

        // 低优先级关键词
        String[] lowKeywords = {"随便", "有空", "以后", "改天", "Optional", "可选",
                "闲暇", "周末", "放假", "休息", "娱乐", "游戏"};
        for (String kw : lowKeywords) {
            if (lower.contains(kw)) {
                return 1; // 低优先级
            }
        }

        return 2; // 默认中优先级
    }

    /**
     * 获取分类的图标颜色
     */
    public static int getCategoryColor(String category) {
        switch (category) {
            case "工作": return 0xFF5C6BC0;  // 靛蓝色
            case "学习": return 0xFF42A5F5;  // 蓝色
            case "生活": return 0xFF66BB6A;  // 绿色
            case "健康": return 0xFFEF5350;  // 红色
            case "娱乐": return 0xFFAB47BC;  // 紫色
            default: return 0xFF78909C;      // 灰色
        }
    }
}
