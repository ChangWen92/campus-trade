package org.example.campustrade.exception;

/**
 * ClassName: BusinessException
 *
 * @Author 高宇
 * @Create 2026/5/29 15:02
 * @Version 1.0
 */

public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}