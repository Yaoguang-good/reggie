package com.example.demo.common;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * 统一响应结构：{@code {code, msg, data, map}}。
 * code = 1 成功，code = 0 失败。
 */
@Data
public class R<T> {

    private Integer code;
    private String msg;
    private T data;
    private Map<String, Object> map = new HashMap<>();

    public static <T> R<T> ok() {
        return ok(null);
    }

    public static <T> R<T> ok(T data) {
        R<T> r = new R<>();
        r.setCode(1);
        r.setData(data);
        return r;
    }

    public static <T> R<T> error(String msg) {
        R<T> r = new R<>();
        r.setCode(0);
        r.setMsg(msg);
        return r;
    }

    public R<T> add(String key, Object value) {
        map.put(key, value);
        return this;
    }
}
