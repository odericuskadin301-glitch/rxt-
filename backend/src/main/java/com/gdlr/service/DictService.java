package com.gdlr.service;

import com.gdlr.model.VO.DictItemVO;

import java.util.List;

/**
 * M13-04 字典查询，供前端下拉框与状态渲染。
 */
public interface DictService {

    /** 按字典类型查询字典项，按 sort 升序。 */
    List<DictItemVO> items(String type);
}
