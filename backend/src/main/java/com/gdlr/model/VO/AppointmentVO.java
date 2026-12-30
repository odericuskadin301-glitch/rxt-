package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 专家预约单
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AppointmentVO {
    private String id;                 //预约 ID
    private String expertId;           //专家 ID
    private String expertName;         //专家姓名
    private String expertAvatar;       //专家头像
    private String userId;             //预约人 ID
    private String userName;           //预约人昵称
    private String phone;              //联系电话
    private String appointmentTime;    //预约时间
    private Integer duration;          //预计时长，单位分钟
    private String topic;              //指导主题
    private String description;        //问题描述
    private Integer appointmentStatus; //预约状态，见 AppointmentStatusEnum
    private String handleRemark;       //专家处理意见/拒绝原因
    private String createdAt;          //提交时间
}
