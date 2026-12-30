package com.gdlr.service;

import com.gdlr.common.api.PageResult;
import com.gdlr.model.DTO.*;
import com.gdlr.model.VO.CommentVO;
import jakarta.validation.Valid;

/**
 * M05 评论。
 */
public interface CommentService {
    PageResult<CommentVO> list(@Valid CommentListForm form);

    CommentVO create(@Valid CommentCreateForm form);

    void delete(String id);

    PageResult<CommentVO> myPage(CommentMyPageForm form);

    PageResult<CommentVO> managePage(CommentManagePageForm form);

    void changeStatus(String id, CommentStatusForm form);
}
