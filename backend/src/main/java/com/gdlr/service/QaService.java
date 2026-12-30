package com.gdlr.service;

import com.gdlr.common.api.PageResult;
import com.gdlr.model.DTO.*;
import com.gdlr.model.VO.AnswerVO;
import com.gdlr.model.VO.QaVO;
import jakarta.validation.Valid;

/**
 * M06 专家问答（M06-07 ~ M06-18）。
 */
public interface QaService {
    PageResult<QaVO> page(QaPageForm form);

    PageResult<QaVO> search(QaSearchForm form);

    QaVO detail(String id);

    QaVO create(@Valid QaCreateForm form);

    PageResult<QaVO> myPage(QaMyPageForm form);

    QaVO myDetail(String id);

    QaVO modify(String id, QaModForm form);

    void delete(String id);

    void close(String id);

    AnswerVO answer(String id, @Valid QaAnswerForm form);

    PageResult<QaVO> expertPending(QaExpertPageForm form);

    PageResult<QaVO> expertAnswered(QaExpertPageForm form);
}
