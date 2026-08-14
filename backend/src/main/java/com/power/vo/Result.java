package com.power.vo;

import lombok.Data;
import java.util.List;

@Data
public class Result<T> {
    private boolean success;
    private String message;
    private T data;
    private long total;

    public static <T> Result<T> ok(T data) {
        Result<T> r = new Result<>();
        r.setSuccess(true);
        r.setMessage("操作成功");
        r.setData(data);
        return r;
    }

    public static <T> Result<T> ok(T data, long total) {
        Result<T> r = ok(data);
        r.setTotal(total);
        return r;
    }

    public static <T> Result<T> fail(String message) {
        Result<T> r = new Result<>();
        r.setSuccess(false);
        r.setMessage(message);
        return r;
    }
}
