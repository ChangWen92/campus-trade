package org.example.campustrade.config;


import io.jsonwebtoken.JwtException;
import lombok.extern.slf4j.Slf4j;
import org.example.campustrade.common.Result;
import org.example.campustrade.exception.BusinessException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * ClassName: GlobalExceptionHandler
 *
 * @Author 高宇
 * @Create 2026/5/29 15:02
 * @Version 1.0
 */


@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public Result handleBusinessException(BusinessException e) {
        return Result.error(e.getMessage());
    }

    @ExceptionHandler(JwtException.class)
    public Result handleJwtException(JwtException e) {
        return Result.error("登录已过期，请重新登录");
    }

    @ExceptionHandler(RuntimeException.class)
    public Result handleRuntimeException(RuntimeException e) {
        e.printStackTrace();
        return Result.error(e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public Result handleException(Exception e) {
        e.printStackTrace();
        return Result.error("系统繁忙，请稍后再试");
    }
}
