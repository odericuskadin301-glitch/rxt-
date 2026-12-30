package com.gdlr.common.exception;

import com.gdlr.common.api.ApiError;
import com.gdlr.common.api.Result;
import com.gdlr.common.web.OperationLogInterceptor;
import com.gdlr.model.ENUMS.ResultCodeEnum;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.List;

@Slf4j
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)//提高优先级
public class GlobalExceptionHandler {

    //=====================
    @ExceptionHandler(BizException.class)
    public Result<Object> handleBiz(BizException e, HttpServletRequest req){
        req.setAttribute(OperationLogInterceptor.ERROR_ATTRIBUTE, e.getCode() + " " + e.getMessage());
        log.warn("biz-exception: code={},msg={},path={},requestId={}",
                e.getCode(),e.getMessage(),req.getRequestURI(), MDC.get("requestId"));
        return Result.fail(e.getCode(),e.getMessage(),e.getData());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<ApiError> handleValid(MethodArgumentNotValidException e, HttpServletRequest req){
        List<ApiError.FieldError> errors = e.getBindingResult().getFieldErrors().stream()
                .map(f -> new ApiError.FieldError(f.getField(), f.getDefaultMessage()))
                .toList();
        req.setAttribute(OperationLogInterceptor.ERROR_ATTRIBUTE, ResultCodeEnum.PARAM_INVALID.getDesc());
        return Result.fail(ResultCodeEnum.PARAM_INVALID, new ApiError(errors));
    }

    /**
     * 上传文件超过 multipart 限制（接口文档 M13-01 A0413）。
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public Result<Object> handleUploadTooLarge(MaxUploadSizeExceededException e){
        log.warn("upload-too-large: {}", e.getMessage());
        return Result.fail(ResultCodeEnum.FILE_INVALID, "上传文件超过大小限制");
    }
}
