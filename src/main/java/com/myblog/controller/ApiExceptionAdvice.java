package com.myblog.controller;

import com.myblog.dto.Result;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.NoSuchElementException;

/**
 * 门口的统一道歉话术:Service 抛什么,这里就翻译成什么。
 * 成功和失败共用同一个 {code, message, data} 骨架。
 */
@RestControllerAdvice
public class ApiExceptionAdvice {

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
}