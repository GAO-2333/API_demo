package com.example.API_demo.service;

import com.example.API_demo.entity.ChatRecord;
import com.example.API_demo.mapper.ChatRecordMapper;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class AiService {

    @Value("${zhipu.api.key}")
    private String apiKey;

    @Value("${zhipu.api.url}")
    private String apiUrl;

    @Value("${zhipu.model}")
    private String model;

    @Autowired
    private ChatRecordMapper chatRecordMapper;

    private final ExecutorService executor = Executors.newCachedThreadPool();
    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .build();
    private final Gson gson = new Gson();

    /**
     * 同步对话（需要传入用户ID）
     */
    public String chat(String userMessage, Long userId) throws IOException {
        String answer = callAi(userMessage);
        saveChatRecord(userId, userMessage, answer);
        return answer;
    }

    /**
     * 流式对话（需要传入用户ID）
     */
    public SseEmitter chatStream(String userMessage, Long userId) {
        SseEmitter emitter = new SseEmitter(60000L);

        executor.execute(() -> {
            try {
                String answer = callAiStreamAndSave(userMessage, userId, emitter);
            } catch (Exception e) {
                emitter.completeWithError(e);
            }
        });

        return emitter;
    }

    /**
     * 调用AI API（同步）
     */
    private String callAi(String userMessage) throws IOException {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "user", "content", userMessage));
        requestBody.put("messages", messages);

        Request request = new Request.Builder()
                .url(apiUrl)
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(gson.toJson(requestBody), okhttp3.MediaType.parse("application/json")))
                .build();

        try (Response response = client.newCall(request).execute()) {
            String respBody = response.body().string();

            if (!response.isSuccessful()) {
                return "API调用失败，状态码：" + response.code();
            }

            JsonObject json = JsonParser.parseString(respBody).getAsJsonObject();
            return json.getAsJsonArray("choices").get(0).getAsJsonObject()
                    .getAsJsonObject("message").get("content").getAsString();
        }
    }

    /**
     * 流式调用AI并保存完整回答
     */
    private String callAiStreamAndSave(String userMessage, Long userId, SseEmitter emitter) throws IOException {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        requestBody.put("stream", true);

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "user", "content", userMessage));
        requestBody.put("messages", messages);

        Request request = new Request.Builder()
                .url(apiUrl)
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(gson.toJson(requestBody), okhttp3.MediaType.parse("application/json")))
                .build();

        StringBuilder fullAnswer = new StringBuilder();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String errorMsg = "API调用失败：" + response.code();
                emitter.send(SseEmitter.event().name("error").data(errorMsg));
                emitter.complete();
                return errorMsg;
            }

            ResponseBody body = response.body();
            if (body != null) {
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(body.byteStream(), StandardCharsets.UTF_8)
                );

                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.startsWith("data: ")) {
                        String data = line.substring(6);

                        if ("[DONE]".equals(data)) {
                            break;
                        }

                        try {
                            JsonObject json = JsonParser.parseString(data).getAsJsonObject();
                            JsonArray choices = json.getAsJsonArray("choices");
                            if (choices != null && choices.size() > 0) {
                                JsonObject delta = choices.get(0).getAsJsonObject().getAsJsonObject("delta");
                                if (delta != null && delta.has("content")) {
                                    String content = delta.get("content").getAsString();
                                    fullAnswer.append(content);
                                    emitter.send(SseEmitter.event().name("message").data(content, MediaType.TEXT_PLAIN));
                                }
                            }
                        } catch (Exception e) {
                            // 忽略解析错误
                        }
                    }
                }
            }

            // 流式输出完成后，保存完整对话到数据库
            if (fullAnswer.length() > 0) {
                saveChatRecord(userId, userMessage, fullAnswer.toString());
            }

            emitter.send(SseEmitter.event().name("done").data("[DONE]"));
            emitter.complete();

        } catch (Exception e) {
            emitter.send(SseEmitter.event().name("error").data("流式调用失败：" + e.getMessage()));
            emitter.complete();
            throw e;
        }

        return fullAnswer.toString();
    }

    /**
     * 保存对话记录
     */
    private void saveChatRecord(Long userId, String question, String answer) {
        ChatRecord record = new ChatRecord();
        record.setUserId(userId);
        record.setQuestion(question);
        record.setAnswer(answer);
        record.setCreateTime(LocalDateTime.now());

        chatRecordMapper.insert(record);
        System.out.println("对话记录已保存，用户ID：" + userId + "，记录ID：" + record.getId());
    }
}