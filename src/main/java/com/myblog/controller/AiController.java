package com.myblog.controller;

import com.myblog.dto.Result;
import com.myblog.service.AiService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/ai")
public class AiController {
    private final AiService aiService;
    public AiController(AiService aiService) { this.aiService = aiService; }

    /** 请求体 { "articleId": 1 } —— 只送 id;文章从库里来,不从前端来 */
    @PostMapping("/articles/summarize")
    public Result<Map<String, String>> summarize(@RequestBody Map<String, Long> body) {
        Long articleId = body.get("articleId");
        String summary = aiService.summarize(articleId);
        return Result.ok(Map.of("summary", summary));
        // ★ 对照:你的 Result 工厂方法若叫 success(像 W11 的 DELETE 那样),就写 Result.success(...)
        //   照 W08 ArticleController 的现有写法抄,别混用
    }
}