package com.myblog.controller;

import com.myblog.service.AiService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/ai")
public class AiStreamController {
    private final AiService aiService;
    public AiStreamController(AiService aiService) { this.aiService = aiService; }

    /**
     * GET /ai/articles/summarize/stream?articleId=1
     * Content-Type: text/event-stream
     * 事件形状(canonical):data: {"text":"..."} × N,最后 data: {"done":true}
     */
    @GetMapping(value = "/articles/summarize/stream",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@RequestParam Long articleId) {
        SseEmitter emitter = new SseEmitter(60_000L);   // 显式超时,别让它悬着
        new Thread(() -> {                              // 教学版:独立线程边读边发
            try {
                aiService.streamSummarize(articleId, emitter);
                emitter.complete();                     // 诚实收尾,不是沉默断开
            } catch (Exception e) {
                emitter.completeWithError(e);           // 中途死也要让人看见
            }
        }).start();
        return emitter;
    }
}