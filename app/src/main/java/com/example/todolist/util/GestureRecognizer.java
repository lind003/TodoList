package com.example.todolist.util;

import android.util.Log;

import com.google.mediapipe.tasks.components.containers.NormalizedLandmark;
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarkerResult;

import java.util.List;

/**
 * AI 手势识别引擎
 * 基于 MediaPipe HandLandmarker 的21个手部关键点
 * 识别自定义手势控制番茄钟
 */
public class GestureRecognizer {

    private static final String TAG = "GestureRecognizer";

    // 指尖关键点索引
    private static final int THUMB_TIP = 4;
    private static final int INDEX_TIP = 8;
    private static final int MIDDLE_TIP = 12;
    private static final int RING_TIP = 16;
    private static final int PINKY_TIP = 20;

    // 手指根部关键点索引（MCP关节）
    private static final int THUMB_MCP = 2;
    private static final int INDEX_MCP = 5;
    private static final int MIDDLE_MCP = 9;
    private static final int RING_MCP = 13;
    private static final int PINKY_MCP = 17;

    // 手指伸直判定阈值
    private static final float EXTENDED_THRESHOLD = 0.05f;

    /**
     * 手势类型枚举
     */
    public enum GestureType {
        NONE,           // 无手势/未识别
        OPEN_PALM,      // ✋ 手掌张开 → 暂停
        THUMBS_UP,      // 👍 竖大拇指 → 继续
        FIST,           // ✊ 握拳 → 停止/重置
        VICTORY,        // ✌️ V手势
        POINTING        // ☝️ 食指指
    }

    /**
     * 识别手势
     * @param result MediaPipe HandLandmarker 识别结果
     * @return 识别到的手势类型
     */
    public GestureType recognize(HandLandmarkerResult result) {
        if (result == null || result.handedness().isEmpty()) {
            return GestureType.NONE;
        }

        // 获取第一只手的 landmarks
        List<NormalizedLandmark> landmarks = result.landmarks().get(0);
        if (landmarks == null || landmarks.size() < 21) {
            return GestureType.NONE;
        }

        // 判断每个手指是否伸直
        boolean[] fingers = checkFingersExtended(landmarks);

        // 根据手指状态识别手势
        return matchGesture(fingers);
    }

    /**
     * 检测每个手指是否伸直
     */
    private boolean[] checkFingersExtended(List<NormalizedLandmark> landmarks) {
        boolean[] extended = new boolean[5];

        // 大拇指：比较指尖和指根的 x 坐标差（水平方向）
        float thumbTipX = landmarks.get(THUMB_TIP).x();
        float thumbMcpX = landmarks.get(THUMB_MCP).x();
        extended[0] = Math.abs(thumbTipX - thumbMcpX) > EXTENDED_THRESHOLD * 2;

        // 食指：指尖 y < 指根 y（手指向上伸直）
        extended[1] = landmarks.get(INDEX_TIP).y() < landmarks.get(INDEX_MCP).y() - EXTENDED_THRESHOLD;

        // 中指
        extended[2] = landmarks.get(MIDDLE_TIP).y() < landmarks.get(MIDDLE_MCP).y() - EXTENDED_THRESHOLD;

        // 无名指
        extended[3] = landmarks.get(RING_TIP).y() < landmarks.get(RING_MCP).y() - EXTENDED_THRESHOLD;

        // 小指
        extended[4] = landmarks.get(PINKY_TIP).y() < landmarks.get(PINKY_MCP).y() - EXTENDED_THRESHOLD;

        return extended;
    }

    /**
     * 根据手指伸展状态匹配手势
     */
    private GestureType matchGesture(boolean[] fingers) {
        boolean thumb = fingers[0];
        boolean index = fingers[1];
        boolean middle = fingers[2];
        boolean ring = fingers[3];
        boolean pinky = fingers[4];

        // ✊ 握拳：所有手指弯曲
        if (!thumb && !index && !middle && !ring && !pinky) {
            Log.d(TAG, "识别到: ✊ 握拳");
            return GestureType.FIST;
        }

        // ✋ 手掌张开：所有手指伸直
        if (thumb && index && middle && ring && pinky) {
            Log.d(TAG, "识别到: ✋ 手掌张开");
            return GestureType.OPEN_PALM;
        }

        // 👍 竖大拇指：只有大拇指伸直
        if (thumb && !index && !middle && !ring && !pinky) {
            Log.d(TAG, "识别到: 👍 竖大拇指");
            return GestureType.THUMBS_UP;
        }

        // ✌️ V手势：食指+中指伸直，其他弯曲
        if (!thumb && index && middle && !ring && !pinky) {
            Log.d(TAG, "识别到: ✌️ V手势");
            return GestureType.VICTORY;
        }

        // ☝️ 食指指：只有食指伸直
        if (!thumb && index && !middle && !ring && !pinky) {
            Log.d(TAG, "识别到: ☝️ 食指指");
            return GestureType.POINTING;
        }

        return GestureType.NONE;
    }

    /**
     * 获取手势名称（用于UI显示）
     */
    public static String getGestureName(GestureType gesture) {
        switch (gesture) {
            case OPEN_PALM: return "✋ 手掌张开";
            case THUMBS_UP: return "👍 竖大拇指";
            case FIST: return "✊ 握拳";
            case VICTORY: return "✌️ V手势";
            case POINTING: return "☝️ 食指指";
            default: return "未识别";
        }
    }

    /**
     * 获取手势对应操作说明
     */
    public static String getGestureAction(GestureType gesture) {
        switch (gesture) {
            case OPEN_PALM: return "⏸️ 暂停计时";
            case THUMBS_UP: return "▶️ 继续计时";
            case FIST: return "⏹️ 停止重置";
            case VICTORY: return "✌️ 完成";
            case POINTING: return "☝️ 标记";
            default: return "";
        }
    }
}