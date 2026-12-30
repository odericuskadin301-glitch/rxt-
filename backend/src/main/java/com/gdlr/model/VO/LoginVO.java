package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录成功返回的令牌与用户概要
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginVO {
    private String accessToken;  //访问令牌，放入 Authorization 头
    private String refreshToken; //刷新令牌，仅用于刷新接口
    private String tokenType;    //固定为 Bearer
    private Integer expiresIn;   //accessToken 有效期，单位秒
    private UserVO userInfo;     //当前登录用户信息
}
