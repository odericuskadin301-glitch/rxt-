package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 专家问答详情
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class QaVO {
    private String id;              //问答 ID
    private String title;           //问题标题
    private String content;         //问题描述
    private List<String> images;    //问题图片
    private String fieldCode;       //问题领域编码
    private String fieldName;       //领域名称
    private String askerId;         //提问人 ID
    private String askerName;       //提问人昵称
    private String askerAvatar;     //提问人头像
    private String expertId;        //指定专家 ID，可为空
    private Integer qaStatus;       //问答状态，见 QaStatusEnum
    private Integer answerCount;    //回复数量
    private List<AnswerVO> answers; //专家回复列表，详情接口返回
    private String createdAt;       //提问时间
    private String updatedAt;       //更新时间
}
