package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 全站搜索结果项
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SearchResultVO {
    private String type;               //结果类型：GOODS / DEMAND / KNOWLEDGE / EXPERT
    private String id;                 //对象 ID
    private String title;              //标题
    private String summary;            //摘要
    private String coverUrl;           //封面图
    private Map<String, Object> extra; //附加信息，如价格、数量
    private String createdAt;          //发布时间
}
