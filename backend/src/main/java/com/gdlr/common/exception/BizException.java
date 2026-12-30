package com.gdlr.common.exception;

import com.gdlr.model.ENUMS.ResultCodeEnum;
import lombok.Getter;

/**
 * 自定义业务异常类
 */
@Getter
public class BizException extends RuntimeException{
    private final String code;
    private final transient Object data; //可选

    public BizException(String code,String message,Object data){
        super(message);
        this.code = code;
        this.data = data;
    }

    public BizException(ResultCodeEnum rc){
        this(rc.getCode(),rc.getDesc(),null);
    }

    public BizException(ResultCodeEnum rc,String message){
        this(rc.getCode(),message,null);
    }

    public BizException(String code,String message){
        this(code,message,null);
    }

}
