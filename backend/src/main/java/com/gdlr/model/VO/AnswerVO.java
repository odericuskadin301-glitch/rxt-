package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 专家回复
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AnswerVO {
    private String id;           //回复 ID
    private String qaId;         //问答 ID
    private String expertId;     //专家 ID
    private String expertName;   //专家姓名
    private String expertAvatar; //专家头像
    private String content;      //回复内容
    private String createdAt;    //回复时间
}
