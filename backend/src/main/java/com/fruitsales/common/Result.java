package com.fruitsales.common;

import lombok.Data;

/**
 * 统一响应结果封装类
 * 用于统一后端接口的返回格式，包含状态码、消息和数据
 *
 * @param <T> 返回数据的类型
 */
@Data
public class Result<T> {

    /** 状态码：200表示成功，其他表示失败 */
    private int code;

    /** 提示消息 */
    private String message;

    /** 返回的数据 */
    private T data;

    /**
     * 成功响应（无数据）
     */
    public static <T> Result<T> success() {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("操作成功");
        return result;
    }

    /**
     * 成功响应（带数据）
     *
     * @param data 返回的数据
     */
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("操作成功");
        result.setData(data);
        return result;
    }

    /**
     * 失败响应（带消息）
     *
     * @param message 错误提示消息
     */
    public static <T> Result<T> error(String message) {
        Result<T> result = new Result<>();
        result.setCode(500);
        result.setMessage(message);
        return result;
    }

    /**
     * 失败响应（带状态码和消息）
     *
     * @param code    自定义状态码
     * @param message 错误提示消息
     */
    public static <T> Result<T> error(int code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }
}
