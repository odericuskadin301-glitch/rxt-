package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 操作日志
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LogVO {
    private String id;        //日志 ID
    private String userId;    //操作人 ID
    private String userName;  //操作人
    private String role;      //角色
    private String operation; //操作类型
    private String method;    //请求方法
    private String path;      //接口路径
    private String ip;        //来源 IP
    private Integer costMs;   //耗时（毫秒）
    private String result;    //结果：SUCCESS / FAIL
    private String errorMsg;  //失败原因
    private String createdAt; //操作时间
}
