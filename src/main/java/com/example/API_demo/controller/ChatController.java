package com.example.API_demo.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.API_demo.entity.ChatRecord;
import com.example.API_demo.mapper.ChatRecordMapper;
import com.example.API_demo.service.AiService;
import com.example.API_demo.utils.RateLimiter;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private AiService aiService;

    @Autowired
    private ChatRecordMapper chatRecordMapper;

    @Autowired
    private RateLimiter rateLimiter;

    // 限流配置：每个用户每分钟最多5次请求
    private static final int RATE_LIMIT = 5;
    private static final int RATE_WINDOW = 60;

    @PostMapping
    public String chat(@RequestBody Map<String, String> request, HttpServletRequest httpRequest) {
        String question = request.get("question");
        if (question == null || question.trim().isEmpty()) {
            return "问题不能为空";
        }

        // 从请求中获取当前登录用户ID
        Long userId = (Long) httpRequest.getAttribute("userId");
        if (userId == null) {
            return "未登录";
        }

        // 限流检查
        String userKey = "user_" + userId;
        if (!rateLimiter.isAllowed(userKey, RATE_LIMIT, RATE_WINDOW)) {
            return "请求过于频繁，请稍后再试！每分钟最多" + RATE_LIMIT + "次请求。";
        }

        try {
            return aiService.chat(question, userId);
        } catch (IOException e) {
            e.printStackTrace();
            return "AI服务调用失败：" + e.getMessage();
        }
    }

    private void saveChatRecord(Long userId, String question, String answer) {
        ChatRecord record = new ChatRecord();
        record.setUserId(userId);
        record.setQuestion(question);
        record.setAnswer(answer);
        record.setCreateTime(LocalDateTime.now());
        chatRecordMapper.insert(record);
    }

    // 流式接口（SSE）
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chatStream(@RequestParam String question, HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        if (userId == null) {
            SseEmitter emitter = new SseEmitter();
            emitter.completeWithError(new RuntimeException("未登录"));
            return emitter;
        }
        return aiService.chatStream(question, userId);
    }
    // 查询历史记录
    @GetMapping("/history")
    public List<ChatRecord> getHistory(HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        // 只查询当前用户的历史记录
        return chatRecordMapper.selectList(
                new LambdaQueryWrapper<ChatRecord>().eq(ChatRecord::getUserId, userId)
        );
    }

    // 查询单条记录
    @GetMapping("/{id}")
    public ChatRecord getById(@PathVariable Long id) {
        return chatRecordMapper.selectById(id);
    }
}