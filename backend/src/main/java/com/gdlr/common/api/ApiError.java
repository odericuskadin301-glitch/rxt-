package com.gdlr.common.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 参数校验失败时 data 中的错误明细结构
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiError {
    private List<FieldError> errors; //字段级错误集合

    /**
     * 字段级错误
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class FieldError {
        private String field;        //出错字段名，与请求参数名一致
        private String message;      //错误说明，可直接展示
    }
}
