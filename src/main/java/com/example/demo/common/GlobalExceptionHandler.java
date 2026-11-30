package com.example.demo.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Map<String, String> DUPLICATE_FIELDS = Map.of("PRIMARY", "主键");

    @ExceptionHandler(CustomException.class)
    public R<?> handleCustomException(CustomException e) {
        return R.error(e.getMessage());
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public R<?> handleDuplicateKeyException(DuplicateKeyException e) {
        log.warn("唯一约束冲突: {}", e.getMessage());
        String message = String.valueOf(e.getMessage());
        for (Map.Entry<String, String> entry : DUPLICATE_FIELDS.entrySet()) {
            if (message.contains(entry.getKey())) {
                return R.error(entry.getValue() + "已存在");
            }
        }
        return R.error("数据已存在");
    }

    @ExceptionHandler(Exception.class)
    public R<?> handleException(Exception e) {
        log.error("系统异常", e);
        return R.error("未知错误");
    }
}
