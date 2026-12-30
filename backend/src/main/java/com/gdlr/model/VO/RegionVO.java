package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 省市区树节点
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegionVO {
    private String id;               //地区编码
    private String name;             //地区名称
    private Integer level;           //层级：1 省、2 市、3 区县
    private String parentId;         //父级编码，省级为 0
    private List<RegionVO> children; //子节点，末级为 []
}
