package com.gdlr.common.api;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gdlr.model.ENUMS.ResultCodeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.slf4j.MDC;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Result<T> {
    private String code;
    private String message;
    private T data;
    private String requestId;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp;

    public static <T> Result<T> ok(T data){
        return build(ResultCodeEnum.SUCCESS.getCode(), ResultCodeEnum.SUCCESS.getDesc(),data);
    }

    public static Result<Void> ok(){
        return build(ResultCodeEnum.SUCCESS.getCode(), ResultCodeEnum.SUCCESS.getDesc(),null);
    }

    public static <T> Result<T> fail(ResultCodeEnum rc){
        return build(rc.getCode(),rc.getDesc(),null);
    }

    public static <T> Result<T> fail(ResultCodeEnum rc,T data){
        return build(rc.getCode(),rc.getDesc(),data);
    }

    public static <T> Result<T> fail(String code,String message,T data){
        return build(code,message,data);
    }

    private static <T> Result<T> build(String code,String message,T data){
        Result<T> r = new Result<>();
        r.code = code;
        r.message = message;
        r.data = data;
        r.requestId = MDC.get("requestId");
        r.timestamp = LocalDateTime.now();
        return r;
    }


}
