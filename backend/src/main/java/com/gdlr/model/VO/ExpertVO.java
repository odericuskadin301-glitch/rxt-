package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 专家信息
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExpertVO {
    private String id;                 //专家 ID
    private String userId;             //关联用户 ID
    private String name;               //专家姓名
    private String avatarUrl;          //头像
    private String fieldCode;          //专业领域编码
    private String fieldName;          //专业领域名称
    private String title;              //职称，如 高级农艺师
    private String organization;       //所属机构
    private String province;           //服务地区-省
    private String city;               //服务地区-市
    private String introduction;       //个人简介
    private List<String> serviceModes; //服务方式：ONLINE 在线问答、OFFLINE 线下指导
    private BigDecimal rating;         //评分，0-5
    private Integer answeredCount;     //累计回复数
    private Integer appointmentCount;  //累计预约数
    private Integer status;            //状态：1 正常、0 停用
    private String createdAt;          //入驻时间
}
