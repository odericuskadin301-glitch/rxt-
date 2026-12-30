package com.gdlr.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.gdlr.Util.IdGenerator;
import com.gdlr.common.api.PageResult;
import com.gdlr.common.exception.BizException;
import com.gdlr.mapper.*;
import com.gdlr.model.DTO.*;
import com.gdlr.model.ENUMS.CommentErrorEnum;
import com.gdlr.model.ENUMS.ResultCodeEnum;
import com.gdlr.model.ENUMS.TargetTypeEnum;
import com.gdlr.model.QUERY.CommentQuery;
import com.gdlr.model.VO.CommentVO;
import com.gdlr.model.entity.Comment;
import com.gdlr.model.entity.FileInfo;
import com.gdlr.security.LoginUser;
import com.gdlr.security.SecurityUtils;
import com.gdlr.service.CommentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * M05 评论实现：M05-01 ~ M05-06。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private static final int MAX_IMAGE_SIZE = 3;
    private static final int MAX_CHILD_REPLIES = 3;
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;

    private static final int STATUS_NORMAL = 1;
    private static final int STATUS_HIDDEN = 2;

    private static final String ROLE_ADMIN = "ADMIN";

    private static final TypeReference<List<String>> IMAGES_TYPE = new TypeReference<>() {
    };

    private final CommentMapper commentMapper;
    private final FileInfoMapper fileInfoMapper;
    private final GoodsMapper goodsMapper;
    private final DemandMapper demandMapper;
    private final KnowledgeMapper knowledgeMapper;
    private final QaMapper qaMapper;
    private final IdGenerator idGenerator;
    private final ObjectMapper objectMapper;

    /* ---------------- M05-01 评论列表 ---------------- */

    @Override
    public PageResult<CommentVO> list(CommentListForm form) {
        String targetType = normalizeTargetType(form.getTargetType());
        Long targetId = parseId(form.getTargetId(), "targetId");
        requireTarget(targetType, targetId);

        LoginUser viewer = currentUserOrNull();
        CommentQuery query = new CommentQuery();
        query.setPageNum(form.getPageNum());
        query.setPageSize(form.getPageSize());
        query.setTargetType(targetType);
        query.setTargetId(String.valueOf(targetId));
        query.setTopLevelOnly(true);
        query.setViewerUserId(viewer == null ? null : Long.valueOf(viewer.userId()));
        query.setAdminView(viewer != null && ROLE_ADMIN.equalsIgnoreCase(viewer.role()));
        return queryPage(query, true);
    }

    /* ---------------- M05-02 发表评论 ---------------- */

    @Override
    public CommentVO create(CommentCreateForm form) {
        Long userId = SecurityUtils.currentUserId();
        String targetType = normalizeTargetType(form.getTargetType());
        Long targetId = parseId(form.getTargetId(), "targetId");
        requireTarget(targetType, targetId);

        if (form.getImageFileIds() != null && form.getImageFileIds().size() > MAX_IMAGE_SIZE) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "评论图片最多 " + MAX_IMAGE_SIZE + " 张");
        }

        long parentId = 0L;
        if (StringUtils.hasText(form.getParentId())) {
            Long pid = parseId(form.getParentId(), "parentId");
            if (pid != 0) {
                Comment parent = commentMapper.findById(pid);
                if (parent == null) {
                    throw new BizException(CommentErrorEnum.COMMENT_NOT_FOUND.getCode(),
                            CommentErrorEnum.COMMENT_NOT_FOUND.getDesc());
                }
                // 回复必须与父评论属于同一目标
                if (!targetType.equals(parent.getTargetType()) || !targetId.equals(parent.getTargetId())) {
                    throw new BizException(CommentErrorEnum.COMMENT_TARGET_NOT_FOUND.getCode(),
                            CommentErrorEnum.COMMENT_TARGET_NOT_FOUND.getDesc());
                }
                // 只保留两级：回复挂在根评论下
                parentId = parent.getParentId() == null || parent.getParentId() == 0L
                        ? parent.getId()
                        : parent.getParentId();
            }
        }

        List<String> imageUrls = resolveImageUrls(form.getImageFileIds());

        Comment comment = new Comment();
        comment.setId(idGenerator.nextId());
        comment.setTargetType(targetType);
        comment.setTargetId(targetId);
        comment.setParentId(parentId);
        comment.setContent(form.getContent().trim());
        comment.setImages(toImagesJson(imageUrls));
        comment.setUserId(userId);
        comment.setStatus(STATUS_NORMAL);
        comment.setCreateBy(userId);
        commentMapper.insert(comment);

        CommentVO vo = commentMapper.findVoById(comment.getId());
        if (vo == null) {
            throw new BizException(CommentErrorEnum.COMMENT_NOT_FOUND.getCode(),
                    CommentErrorEnum.COMMENT_NOT_FOUND.getDesc());
        }
        vo.setImages(imageUrls);
        return vo;
    }

    /* ---------------- M05-03 删除评论 ---------------- */

    @Override
    public void delete(String id) {
        Long commentId = parseId(id, "评论 ID");
        Comment comment = commentMapper.findById(commentId);
        if (comment == null) {
            throw new BizException(CommentErrorEnum.COMMENT_NOT_FOUND.getCode(),
                    CommentErrorEnum.COMMENT_NOT_FOUND.getDesc());
        }
        LoginUser user = SecurityUtils.currentUser();
        boolean admin = ROLE_ADMIN.equalsIgnoreCase(user.role());
        boolean owner = String.valueOf(comment.getUserId()).equals(user.userId());
        if (!admin && !owner) {
            throw new BizException(CommentErrorEnum.COMMENT_NOT_OWNER.getCode(),
                    CommentErrorEnum.COMMENT_NOT_OWNER.getDesc());
        }
        commentMapper.logicDelete(commentId);
        commentMapper.hideChildren(commentId);
    }

    /* ---------------- M05-04 我的评论 ---------------- */

    @Override
    public PageResult<CommentVO> myPage(CommentMyPageForm form) {
        CommentMyPageForm input = form == null ? new CommentMyPageForm() : form;
        Long userId = SecurityUtils.currentUserId();

        CommentQuery query = new CommentQuery();
        query.setPageNum(input.getPageNum());
        query.setPageSize(input.getPageSize());
        query.setTargetType(StringUtils.hasText(input.getTargetType())
                ? normalizeTargetType(input.getTargetType()) : null);
        query.setUserId(String.valueOf(userId));
        query.setViewerUserId(userId);
        query.setAdminView(false);
        query.setTopLevelOnly(false);
        return queryPage(query, false);
    }

    /* ---------------- M05-05 评论管理列表 ---------------- */

    @Override
    public PageResult<CommentVO> managePage(CommentManagePageForm form) {
        CommentManagePageForm input = form == null ? new CommentManagePageForm() : form;
        CommentQuery query = new CommentQuery();
        query.setPageNum(input.getPageNum());
        query.setPageSize(input.getPageSize());
        query.setTargetType(StringUtils.hasText(input.getTargetType())
                ? normalizeTargetType(input.getTargetType()) : null);
        query.setStatus(input.getStatus());
        query.setKeyword(trim(input.getKeyword()));
        query.setAdminView(true);
        query.setTopLevelOnly(false);
        return queryPage(query, false);
    }

    /* ---------------- M05-06 隐藏/恢复评论 ---------------- */

    @Override
    public void changeStatus(String id, CommentStatusForm form) {
        Long commentId = parseId(id, "评论 ID");
        Comment comment = commentMapper.findById(commentId);
        if (comment == null) {
            throw new BizException(CommentErrorEnum.COMMENT_NOT_FOUND.getCode(),
                    CommentErrorEnum.COMMENT_NOT_FOUND.getDesc());
        }
        int status = form.getStatus();
        if (status != STATUS_NORMAL && status != STATUS_HIDDEN) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "评论状态仅支持 1 正常、2 已隐藏");
        }
        commentMapper.updateStatus(commentId, status, trim(form.getRemark()), SecurityUtils.currentUserId());
    }

    /* ---------------- 私有辅助 ---------------- */

    private PageResult<CommentVO> queryPage(CommentQuery query, boolean withChildren) {
        int pageNum = query.getPageNum() == null || query.getPageNum() < 1 ? 1 : query.getPageNum();
        int pageSize = query.getPageSize() == null || query.getPageSize() < 1
                ? DEFAULT_PAGE_SIZE
                : Math.min(query.getPageSize(), MAX_PAGE_SIZE);

        PageHelper.startPage(pageNum, pageSize);
        List<CommentVO> list = commentMapper.pageList(query);
        PageInfo<CommentVO> pageInfo = new PageInfo<>(list);
        fillImages(pageInfo.getList());

        if (withChildren) {
            fillChildren(pageInfo.getList(), query.getViewerUserId(), query.getAdminView());
        }

        return new PageResult<>(pageInfo.getTotal(), pageInfo.getPageNum(), pageInfo.getPageSize(),
                pageInfo.getPages(), pageInfo.getList());
    }

    /** 一级评论附带最多 3 条子回复。 */
    private void fillChildren(List<CommentVO> parents, Long viewerUserId, Boolean adminView) {
        if (parents == null || parents.isEmpty()) {
            return;
        }
        List<Long> parentIds = new ArrayList<>();
        for (CommentVO parent : parents) {
            parentIds.add(Long.valueOf(parent.getId()));
            parent.setChildren(List.of());
        }
        List<CommentVO> children = commentMapper.childrenByParentIds(parentIds, viewerUserId, adminView);
        fillImages(children);

        Map<Long, List<CommentVO>> grouped = new HashMap<>();
        for (CommentVO child : children) {
            Long pid = Long.valueOf(child.getParentId());
            List<CommentVO> bucket = grouped.computeIfAbsent(pid, key -> new ArrayList<>());
            if (bucket.size() < MAX_CHILD_REPLIES) {
                bucket.add(child);
            }
        }
        for (CommentVO parent : parents) {
            parent.setChildren(grouped.getOrDefault(Long.valueOf(parent.getId()), List.of()));
        }
    }

    /** 批量回填 images，避免逐条查询。 */
    private void fillImages(List<CommentVO> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        List<Long> ids = new ArrayList<>();
        for (CommentVO vo : list) {
            ids.add(Long.valueOf(vo.getId()));
        }
        Map<Long, String> rawImages = new HashMap<>();
        for (Comment comment : commentMapper.listImagesByIds(ids)) {
            rawImages.put(comment.getId(), comment.getImages());
        }
        for (CommentVO vo : list) {
            vo.setImages(parseImages(rawImages.get(Long.valueOf(vo.getId()))));
        }
    }

    private List<String> parseImages(String json) {
        if (!StringUtils.hasText(json)) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, IMAGES_TYPE);
        } catch (JsonProcessingException e) {
            log.warn("评论图片不是合法 JSON 数组，已忽略: {}", json);
            return List.of();
        }
    }

    private List<String> resolveImageUrls(List<String> fileIds) {
        if (fileIds == null || fileIds.isEmpty()) {
            return List.of();
        }
        List<String> urls = new ArrayList<>();
        for (String fileId : fileIds) {
            FileInfo file = fileInfoMapper.findById(parseId(fileId, "图片文件 ID"));
            if (file == null) {
                throw new BizException(ResultCodeEnum.PARAM_INVALID, "图片文件不存在");
            }
            urls.add(file.getUrl());
        }
        return urls;
    }

    private String toImagesJson(List<String> urls) {
        if (urls == null || urls.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(urls);
        } catch (JsonProcessingException e) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "评论图片格式不正确");
        }
    }

    /** 将 GOODS/DEMAND/KNOWLEDGE/QA 统一转为枚举 code（小写）。 */
    private String normalizeTargetType(String raw) {
        if (!StringUtils.hasText(raw)) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "targetType 不能为空");
        }
        String name = raw.trim().toUpperCase();
        for (TargetTypeEnum type : TargetTypeEnum.values()) {
            if (type.name().equals(name)) {
                return type.getCode();
            }
        }
        throw new BizException(CommentErrorEnum.COMMENT_TARGET_NOT_FOUND.getCode(),
                CommentErrorEnum.COMMENT_TARGET_NOT_FOUND.getDesc());
    }

    private void requireTarget(String targetType, Long targetId) {
        boolean exists = switch (targetType) {
            case "goods" -> goodsMapper.findById(targetId) != null;
            case "demand" -> demandMapper.findById(targetId) != null;
            case "knowledge" -> knowledgeMapper.findById(targetId) != null;
            case "qa" -> qaMapper.countById(targetId) > 0;
            default -> false;
        };
        if (!exists) {
            throw new BizException(CommentErrorEnum.COMMENT_TARGET_NOT_FOUND.getCode(),
                    CommentErrorEnum.COMMENT_TARGET_NOT_FOUND.getDesc());
        }
    }

    private Long parseId(String id, String label) {
        if (!StringUtils.hasText(id)) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, label + "不能为空");
        }
        try {
            return Long.valueOf(id.trim());
        } catch (NumberFormatException e) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, label + "不合法");
        }
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private LoginUser currentUserOrNull() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser loginUser) {
            return loginUser;
        }
        return null;
    }
}
