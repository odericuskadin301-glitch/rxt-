package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 求购需求详情
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DemandVO {
    private String id;              //需求 ID
    private String title;           //需求标题
    private String categoryId;      //品类 ID
    private String categoryName;    //品类名称
    private BigDecimal quantity;    //求购数量
    private String unit;            //数量单位
    private BigDecimal expectPrice; //期望单价，可为空表示面议
    private String deliveryDate;    //期望交付日期
    private String province;        //交付地区-省
    private String city;            //交付地区-市
    private String description;     //详细说明与质量要求
    private String contactName;     //联系人
    private String contactPhone;    //联系电话（完整号码仅对登录用户返回）
    private Integer demandStatus;   //需求状态，见 DemandStatusEnum
    private Integer auditStatus;    //审核状态，见 AuditStatusEnum
    private String auditRemark;     //审核意见
    private String publisherId;     //发布者 ID
    private String publisherName;   //发布者昵称
    private String createdAt;       //发布时间
}
