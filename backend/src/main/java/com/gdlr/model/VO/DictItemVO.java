package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 字典项结构
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DictItemVO {
    private String code;  //字典编码
    private String name;  //展示名称
    private Integer sort; //排序值，升序
    private Object extra; //扩展信息，可为空
}
