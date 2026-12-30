package com.gdlr.model.QUERY;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 后台用户查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
public class UserQuery extends PageQuery {
    private String keyword;   //用户名、昵称或手机号
    private String role;      //角色码，见 RoleEnum
    private String userType;  //用户类型，见 UserTypeEnum
    private Integer status;   //账号状态，见 StatusEnum
    private String startTime; //注册时间区间起点
    private String endTime;   //注册时间区间终点
}
