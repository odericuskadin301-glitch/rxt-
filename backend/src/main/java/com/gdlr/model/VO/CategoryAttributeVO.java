package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CategoryAttributeVO {
    private String fieldKey;        // 属性编码
    private String fieldName;       // 属性名称
    private String fieldType;       // TEXT / NUMBER / SELECT / DATE
    private List<String> options;   // SELECT 的可选值；其他类型返回空列表
    private Boolean required;       // 是否必填
    private Integer sort;
}
