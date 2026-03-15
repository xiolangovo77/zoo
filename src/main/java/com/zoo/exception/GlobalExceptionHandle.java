package com.zoo.exception;

import com.zoo.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandle {
    @ExceptionHandler
    public Result handleException(Exception e) {
        log.error("全局异常处理器，拦截到异常", e);
        // 业务 RuntimeException 直接返回具体提示，便于前端展示
        if (e instanceof RuntimeException && e.getMessage() != null && !e.getMessage().isEmpty()) {
            return Result.error(e.getMessage());
        }
        return Result.error("对不起，服务器发生异常，请稍后重试");
    }
}
