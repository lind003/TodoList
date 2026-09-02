package com.example.todolist.ai;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * 讯飞星火AI聊天
 * 使用HTTP API + OkHttp
 */
public class XingHuoAI {

    private static final String TAG = "XingHuoAI";

    // 从讯飞控制台获取
    private static final String APPID = "d592576e";
    private static final String API_KEY = "1ae25fafa3415087931bdb3e93d23081";
    private static final String API_SECRET = "YzI2OGQxNzBmYTg3OGQ0MzlmNTI2N2Iw";

    // API地址（v2.0通用接口，OpenAI兼容格式）
    private static final String API_URL = "https://spark-api-open.xf-yun.com/v1/chat/completions";
    private static final String MODEL = "generalv3.5";

    private static final String SYSTEM_PROMPT =
            "你是极简待办清单APP的智能助手，专门帮助用户管理时间、提供待办建议。回答简洁，控制在100字以内。";


    private OkHttpClient client;

    public interface AICallback {
        void onSuccess(String reply);
        void onFailure(String error);
    }

    public XingHuoAI() {
        client = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();
    }

    /**
     * 发送消息给AI
     * @param userMessage 用户输入
     * @param callback 回调接口
     */
    public void chat(String userMessage, AICallback callback) {
        try {
            JSONObject requestBody = buildRequestBody(userMessage);

            Request request = new Request.Builder()
                    .url(API_URL)
                    .header("Authorization", "Bearer " + API_KEY + ":" + API_SECRET)
                    .header("Content-Type", "application/json")
                    .post(RequestBody.create(
                            requestBody.toString(),
                            MediaType.parse("application/json; charset=utf-8")))
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    callback.onFailure("网络错误: " + e.getMessage());
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String body = response.body().string();
                    if (!response.isSuccessful()) {
                        callback.onFailure("HTTP " + response.code() + ": " + body);
                        return;
                    }
                    parseResponse(body, callback);
                }
            });

        } catch (Exception e) {
            callback.onFailure("请求异常: " + e.getMessage());
        }
    }

    /**
     * 构建请求体（OpenAI兼容格式）
     */
    private JSONObject buildRequestBody(String userMessage) throws JSONException {
        JSONObject body = new JSONObject();
        body.put("model", MODEL);

        JSONArray messages = new JSONArray();

        JSONObject system = new JSONObject();
        system.put("role", "system");
        system.put("content", SYSTEM_PROMPT);
        messages.put(system);

        JSONObject user = new JSONObject();
        user.put("role", "user");
        user.put("content", userMessage);
        messages.put(user);

        body.put("messages", messages);
        body.put("temperature", 0.7);
        body.put("max_tokens", 1024);

        return body;
    }


    /**
     * 解析响应
     */
    private void parseResponse(String responseBody, AICallback callback) {
        try {
            JSONObject json = new JSONObject(responseBody);

            if (json.has("error")) {
                callback.onFailure("API错误: " + json.getJSONObject("error").optString("message"));
                return;
            }

            JSONArray choices = json.getJSONArray("choices");
            String content = choices.getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content");

            callback.onSuccess(content.trim());

        } catch (JSONException e) {
            callback.onFailure("解析失败: " + e.getMessage());
        }
    }


    /**
     * 测试连接（调试用）
     */
    public void testConnection(AICallback callback) {
        chat("你好，请简单自我介绍", callback);
    }

    private String bytesToBase64(byte[] bytes) {
        return android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP);
    }
}