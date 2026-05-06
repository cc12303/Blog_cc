package com.blog.common;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.io.Serializable;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Success code */
    public static final int CODE_SUCCESS = 200;
    /** Bad request */
    public static final int CODE_BAD_REQUEST = 400;
    /** Unauthorized */
    public static final int CODE_UNAUTHORIZED = 401;
    /** Forbidden */
    public static final int CODE_FORBIDDEN = 403;
    /** Not found */
    public static final int CODE_NOT_FOUND = 404;
    /** Internal server error */
    public static final int CODE_ERROR = 500;

    private int code;
    private String message;
    private T data;

    public Result() {}

    public Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    // ─── Static factory methods ───

    public static <T> Result<T> success() {
        return new Result<>(CODE_SUCCESS, "success", null);
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(CODE_SUCCESS, "success", data);
    }

    public static <T> Result<T> success(String message, T data) {
        return new Result<>(CODE_SUCCESS, message, data);
    }

    public static <T> Result<T> error(int code, String message) {
        return new Result<>(code, message, null);
    }

    public static <T> Result<T> error(String message) {
        return new Result<>(CODE_ERROR, message, null);
    }

    public static <T> Result<T> badRequest(String message) {
        return new Result<>(CODE_BAD_REQUEST, message, null);
    }

    public static <T> Result<T> unauthorized(String message) {
        return new Result<>(CODE_UNAUTHORIZED, message, null);
    }

    public static <T> Result<T> forbidden(String message) {
        return new Result<>(CODE_FORBIDDEN, message, null);
    }

    public static <T> Result<T> notFound(String message) {
        return new Result<>(CODE_NOT_FOUND, message, null);
    }

    // ─── Getters & Setters ───

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
