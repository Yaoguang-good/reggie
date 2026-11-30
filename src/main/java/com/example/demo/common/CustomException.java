package com.example.demo.common;

/**
 * 业务异常，由全局异常处理器转换为 R.error(message)。
 */
public class CustomException extends RuntimeException {

    public CustomException(String message) {
        super(message);
    }
}
