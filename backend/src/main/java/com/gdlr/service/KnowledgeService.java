package com.gdlr.service;

import com.gdlr.common.api.PageResult;
import com.gdlr.model.DTO.*;
import com.gdlr.model.VO.CategoryVO;
import com.gdlr.model.VO.KnowledgeVO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * M04 农业知识。
 */
public interface KnowledgeService {
    PageResult<KnowledgeVO> page(KnowledgePageForm form);

    PageResult<KnowledgeVO> search(KnowledgeSearchForm form);

    KnowledgeVO detail(String id);

    List<KnowledgeVO> recommend(KnowledgeRecommendForm form);

    PageResult<KnowledgeVO> myPage(KnowledgeMyPageForm form);

    KnowledgeVO publish(@Valid KnowledgePublishForm form);

    KnowledgeVO modify(String id, KnowledgeModForm form);

    void delete(String id);

    void changeStatus(String id, KnowledgeStatusForm form);

    PageResult<KnowledgeVO> auditPage(KnowledgeAuditPageForm form);

    void audit(String id, KnowledgeAuditForm form);

    List<CategoryVO> categories();
}
