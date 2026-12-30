package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 图形验证码
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CaptchaVO {
    private String captchaKey;   //验证码标识，登录/注册时回传
    private String captchaImage; //Base64 编码的图片内容（含 data:image/png;base64, 前缀）
    private Integer expiresIn;   //有效期，单位秒
}
