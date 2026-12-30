package com.gdlr.service;

import com.gdlr.model.VO.RegionVO;

import java.util.List;

/**
 * M13-05 地区树。
 */
public interface RegionService {

    /**
     * 查询地区树。
     *
     * @param parentId 父级编码；不传或传 0 返回完整省市区树，传上级编码返回其下级节点
     */
    List<RegionVO> tree(String parentId);
}
