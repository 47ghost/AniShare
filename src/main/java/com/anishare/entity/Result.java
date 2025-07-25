package com.anishare.entity;


import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.Data;


@Data
@Schema(description = "统一 API 响应体")
public class Result<T> {

    @Schema(description = "业务状态码，0=成功，>0=业务错误，<0=系统错误")
    private int code;
    @Schema(description = "提示消息")
    private String message;
    @Schema(description = "返回数据")
    private T data;

    protected Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(0, "ok", data);
    }
    public static Result<Void> success() {
        return success(null);
    }
    public static Result<Void> error(int code, String msg) {
        return new Result<>(code, msg, null);
    }
}