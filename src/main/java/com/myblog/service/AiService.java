package com.myblog.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.myblog.config.LlmProperties;
import com.myblog.model.Article;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * MyBlog 的第一位"会想的员工" —— 但它和 ArticleService 同级同规矩:
 * 不懂 HTTP 语义之外的事,出错诚实抛异常(Advice 统一翻译成 Result)。
 *
 * 注意:这里抛的都是 IllegalStateException —— 由 ApiExceptionAdvice 翻成 code 502,
 * 前端 postData 读 body.message,用户看到的是人话;千万别让它漏成真正的 HTTP 500。
 */
@Service
public class AiService {

    private final LlmProperties llm;
    private final ArticleService articleService;
    private final RestTemplate rest;
    private final ObjectMapper mapper = new ObjectMapper();

    public AiService(LlmProperties llm, ArticleService articleService) {
        this.llm = llm;
        this.articleService = articleService;
        // 必须设超时:默认的 RestTemplate 没有读超时,上游卡住会一直占着请求线程
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(90));   // 推理模型可能要几十秒
        this.rest = new RestTemplate(factory);
    }

    public String summarize(Long articleId) {
        // ⓪ 先体检:配置缺了就说清楚缺哪个,而不是让 null 传到后面的 Map.of 里炸成 NPE
        requireConfigured();

        // ① 从 Memory(MySQL)加载耐久的真文章 —— 不是前端送来的文本!
        Article article = articleService.getById(articleId);   // 不存在 → 抛 404 族异常

        // ② 双信纸:system 定角色,user 装材料
        String system = "You are MyBlog's writing helper. "
                + "Summarize clearly in a few sentences. "
                + "Use only the given content; do not invent facts.";
        String user = "Title: " + article.getTitle()
                + "\nContent: " + article.getContent();

        // ③ POST 到 LLM(OpenAI 兼容形状;校园网关不同则按其文档改)
        Map<String, Object> request = Map.of(
                "model", llm.getModel(),
                "messages", List.of(
                        Map.of("role", "system", "content", system),
                        Map.of("role", "user", "content", user)));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(llm.getApiKey());   // ← key 只在这里出现,只住在后端

        ResponseEntity<String> resp;
        try {
            resp = rest.postForEntity(
                    llm.getBaseUrl() + "/chat/completions",
                    new HttpEntity<>(request, headers), String.class);
        } catch (HttpClientErrorException.Unauthorized e) {
            throw new IllegalStateException("AI key 无效或缺失(401),请检查 llm.api-key");
        } catch (HttpStatusCodeException e) {
            // 400/402/429/5xx 一律把上游的状态码和一小段原因带出来,别吞成"未知错误"
            throw new IllegalStateException(
                    "AI 上游返回 " + e.getStatusCode().value() + ":" + brief(e.getResponseBodyAsString()));
        } catch (ResourceAccessException e) {
            throw new IllegalStateException(
                    "连不上 AI 服务,请检查网络或 llm.base-url(" + e.getMessage() + ")");
        }

        // ⑤ 从响应 JSON 里抠出 assistant 的文本(路径随服务商调整)
        try {
            JsonNode root = mapper.readTree(resp.getBody());
            String summary = root.path("choices").path(0)
                    .path("message").path("content").asText();
            if (summary == null || summary.isBlank()) {
                throw new IllegalStateException("AI 返回了空摘要,请确认 llm.model 是对话模型");
            }
            return summary;
        } catch (IllegalStateException e) {
            throw e;                                   // 上面那句原样往上抛,别再包一层
        } catch (Exception e) {
            throw new IllegalStateException("解析 AI 响应失败:" + e.getMessage());
        }
    }

    /** 配置体检:三个值缺一个都会让它说不清地失败,不如现在就说清楚 */
    private void requireConfigured() {
        if (blank(llm.getBaseUrl()) || blank(llm.getApiKey()) || blank(llm.getModel())) {
            throw new IllegalStateException(
                    "LLM 配置缺失:请在 application-local.properties 里配置 "
                            + "llm.base-url / llm.api-key / llm.model");
        }
    }

    private static boolean blank(String s) {
        return s == null || s.isBlank();
    }

    private static String brief(String s) {
        if (s == null) {
            return "";
        }
        String t = s.replaceAll("\\s+", " ").trim();
        return t.length() > 160 ? t.substring(0, 160) + "..." : t;
    }
}
