package com.myblog.controller;

import com.myblog.dto.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.NoSuchElementException;

/**
 * 门口的统一道歉话术:Service 抛什么,这里就翻译成什么。
 * 成功和失败共用同一个 {code, message, data} 骨架。
 */
@RestControllerAdvice
public class ApiExceptionAdvice {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionAdvice.class);

    /** "找不到" → code 404 */
    @ExceptionHandler(NoSuchElementException.class)
    public Result<Void> notFound(NoSuchElementException ex) {
        return Result.fail(404, ex.getMessage() == null ? "not found" : ex.getMessage());
    }

    /** "参数不合法" → code 400 */
    @ExceptionHandler(IllegalArgumentException.class)
    public Result<Void> badRequest(IllegalArgumentException ex) {
        return Result.fail(400, ex.getMessage() == null ? "bad request" : ex.getMessage());
    }

    /**
     * "外部依赖出问题了"(AI 上游、配置缺失等) → code 502。
     * 关键点:必须留在 Result 信封里,前端才拿得到中文原因;
     * 一旦漏成真正的 HTTP 500,axios 会先抛 "Request failed with status code 500",
     * 那句人话就再也传不到用户眼前了。
     */
    @ExceptionHandler(IllegalStateException.class)
    public Result<Void> upstreamFailed(IllegalStateException ex) {
        log.warn("upstream/service failed: {}", ex.getMessage());
        return Result.fail(502, ex.getMessage() == null ? "service unavailable" : ex.getMessage());
    }

    /** 兜底:任何没被上面接住的异常,也翻译成 Result,并且把栈写进日志 */
    @ExceptionHandler(Exception.class)
    public Result<Void> unexpected(Exception ex) {
        log.error("unhandled exception", ex);
        return Result.fail(500, "服务器内部错误:" + ex.getClass().getSimpleName());
    }
}
