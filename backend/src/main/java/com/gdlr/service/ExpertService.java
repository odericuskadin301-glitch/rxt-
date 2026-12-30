package com.gdlr.service;

import com.gdlr.common.api.PageResult;
import com.gdlr.model.DTO.ExpertModForm;
import com.gdlr.model.DTO.ExpertPageForm;
import com.gdlr.model.DTO.ExpertSearchForm;
import com.gdlr.model.VO.DictItemVO;
import com.gdlr.model.VO.ExpertVO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * M06 专家资料（M06-01 ~ M06-06）。
 */
public interface ExpertService {
    PageResult<ExpertVO> page(ExpertPageForm form);

    PageResult<ExpertVO> search(ExpertSearchForm form);

    ExpertVO detail(String id);

    List<DictItemVO> fields();

    ExpertVO myProfile();

    ExpertVO modProfile(@Valid ExpertModForm form);
}
