package com.gdlr.service;

import com.gdlr.common.api.PageResult;
import com.gdlr.model.DTO.SearchForm;
import com.gdlr.model.VO.SearchResultVO;

/**
 * M13-06 全站搜索：在商品、需求、知识、专家范围内统一检索。
 */
public interface SearchService {

    PageResult<SearchResultVO> search(SearchForm form);
}
