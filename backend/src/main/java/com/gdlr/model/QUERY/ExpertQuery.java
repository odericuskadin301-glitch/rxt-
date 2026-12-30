package com.gdlr.model.QUERY;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 专家查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
public class ExpertQuery extends PageQuery {
    private String keyword;   //关键字，匹配姓名、机构、简介
    private String fieldCode; //专业领域编码
    private String province;  //所在地区-省
    private String city;      //所在地区-市
    private Integer status;   //账号状态，见 StatusEnum
    private String sort;      //排序方式：default、answeredDesc（回复量）、ratingDesc
}
