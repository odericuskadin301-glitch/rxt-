package com.gdlr.service;

import com.gdlr.common.api.PageResult;
import com.gdlr.model.DTO.*;
import com.gdlr.model.VO.DemandVO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * M03 求购需求。
 */
public interface DemandService {
    PageResult<DemandVO> page(DemandPageForm form);

    PageResult<DemandVO> search(DemandSearchForm form);

    DemandVO detail(String id);

    List<DemandVO> recommend(DemandRecommendForm form);

    PageResult<DemandVO> myPage(DemandMyPageForm form);

    PageResult<DemandVO> mySearch(DemandMySearchForm form);

    DemandVO publish(@Valid DemandPublishForm form);

    DemandVO modify(String id, DemandModForm form);

    void delete(String id);

    void changeStatus(String id, DemandStatusForm form);

    PageResult<DemandVO> auditPage(DemandAuditPageForm form);

    void audit(String id, DemandAuditForm form);
}
