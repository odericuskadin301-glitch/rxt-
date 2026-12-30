package com.gdlr.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.gdlr.Util.IdGenerator;
import com.gdlr.common.api.PageResult;
import com.gdlr.common.exception.BizException;
import com.gdlr.mapper.DictMapper;
import com.gdlr.mapper.ExpertMapper;
import com.gdlr.mapper.FileInfoMapper;
import com.gdlr.mapper.QaMapper;
import com.gdlr.model.DTO.*;
import com.gdlr.model.ENUMS.QaErrorEnum;
import com.gdlr.model.ENUMS.ResultCodeEnum;
import com.gdlr.model.QUERY.QaQuery;
import com.gdlr.model.VO.AnswerVO;
import com.gdlr.model.VO.QaVO;
import com.gdlr.model.entity.Dict;
import com.gdlr.model.entity.Expert;
import com.gdlr.model.entity.FileInfo;
import com.gdlr.model.entity.Qa;
import com.gdlr.model.entity.QaAnswer;
import com.gdlr.security.LoginUser;
import com.gdlr.security.SecurityUtils;
import com.gdlr.service.QaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * M06 专家问答实现：M06-07 ~ M06-18。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QaServiceImpl implements QaService {

    private static final int QA_WAITING = 10;
    private static final int QA_REPLIED = 20;
    private static final int QA_CLOSED = 30;

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;
    private static final int MAX_IMAGE_SIZE = 3;

    private static final String DICT_EXPERT_FIELD = "EXPERT_FIELD";
    private static final String ROLE_ADMIN = "ADMIN";

    private static final TypeReference<List<String>> IMAGES_TYPE = new TypeReference<>() {
    };

    private final QaMapper qaMapper;
    private final ExpertMapper expertMapper;
    private final DictMapper dictMapper;
    private final FileInfoMapper fileInfoMapper;
    private final IdGenerator idGenerator;
    private final ObjectMapper objectMapper;

    /* ---------------- M06-07 问答分页查询 ---------------- */

    @Override
    public PageResult<QaVO> page(QaPageForm form) {
        QaPageForm input = form == null ? new QaPageForm() : form;
        QaQuery query = new QaQuery();
        query.setPageNum(input.getPageNum());
        query.setPageSize(input.getPageSize());
        query.setExcludeClosed(true);
        query.setFieldCode(trim(input.getFieldCode()));
        query.setQaStatus(input.getQaStatus());
        query.setSort("latest");
        return queryPage(query);
    }

    /* ---------------- M06-08 问答条件查询 ---------------- */

    @Override
    public PageResult<QaVO> search(QaSearchForm form) {
        QaSearchForm input = form == null ? new QaSearchForm() : form;
        QaQuery query = new QaQuery();
        query.setPageNum(input.getPageNum());
        query.setPageSize(input.getPageSize());
        query.setExcludeClosed(true);
        query.setKeyword(trim(input.getKeyword()));
        query.setFieldCode(trim(input.getFieldCode()));
        query.setQaStatus(input.getQaStatus());
        query.setSort("latest");
        return queryPage(query);
    }

    /* ---------------- M06-09 问答详情 ---------------- */

    @Override
    public QaVO detail(String id) {
        Long qaId = parseId(id, "问答 ID");
        if (qaMapper.findById(qaId) == null) {
            throw new BizException(QaErrorEnum.QA_NOT_FOUND.getCode(),
                    QaErrorEnum.QA_NOT_FOUND.getDesc());
        }
        return detailVo(qaId);
    }

    /* ---------------- M06-10 提交问题 ---------------- */

    @Override
    public QaVO create(QaCreateForm form) {
        Long userId = SecurityUtils.currentUserId();
        String fieldCode = form.getFieldCode().trim();
        requireFieldCode(fieldCode);
        Long expertId = resolveExpertId(form.getExpertId());

        if (form.getImageFileIds() != null && form.getImageFileIds().size() > MAX_IMAGE_SIZE) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "问题图片最多 " + MAX_IMAGE_SIZE + " 张");
        }
        List<String> imageUrls = resolveImageUrls(form.getImageFileIds());

        Qa qa = new Qa();
        qa.setId(idGenerator.nextId());
        qa.setTitle(form.getTitle().trim());
        qa.setContent(form.getContent());
        qa.setImages(toImagesJson(imageUrls));
        qa.setFieldCode(fieldCode);
        qa.setAskerId(userId);
        qa.setExpertId(expertId);
        qa.setQaStatus(QA_WAITING);
        qa.setCreateBy(userId);
        qa.setUpdateBy(userId);
        qaMapper.insert(qa);

        return detailVo(qa.getId());
    }

    /* ---------------- M06-11 我的提问分页 ---------------- */

    @Override
    public PageResult<QaVO> myPage(QaMyPageForm form) {
        QaMyPageForm input = form == null ? new QaMyPageForm() : form;
        QaQuery query = new QaQuery();
        query.setPageNum(input.getPageNum());
        query.setPageSize(input.getPageSize());
        query.setExcludeClosed(false);
        query.setAskerId(String.valueOf(SecurityUtils.currentUserId()));
        query.setQaStatus(input.getQaStatus());
        query.setSort("latest");
        return queryPage(query);
    }

    /* ---------------- M06-12 我的提问详情 ---------------- */

    @Override
    public QaVO myDetail(String id) {
        Long qaId = parseId(id, "问答 ID");
        Qa qa = qaMapper.findById(qaId);
        if (qa == null) {
            throw new BizException(QaErrorEnum.QA_NOT_FOUND.getCode(),
                    QaErrorEnum.QA_NOT_FOUND.getDesc());
        }
        Long userId = SecurityUtils.currentUserId();
        if (!userId.equals(qa.getAskerId())) {
            throw new BizException(QaErrorEnum.QA_NOT_OWNER.getCode(),
                    QaErrorEnum.QA_NOT_OWNER.getDesc());
        }
        return detailVo(qaId);
    }

    /* ---------------- M06-13 修改提问 ---------------- */

    @Override
    public QaVO modify(String id, QaModForm form) {
        Long qaId = parseId(id, "问答 ID");
        Qa qa = qaMapper.findById(qaId);
        if (qa == null) {
            throw new BizException(QaErrorEnum.QA_NOT_FOUND.getCode(),
                    QaErrorEnum.QA_NOT_FOUND.getDesc());
        }
        Long userId = SecurityUtils.currentUserId();
        if (!userId.equals(qa.getAskerId())) {
            throw new BizException(QaErrorEnum.QA_NOT_OWNER.getCode(),
                    QaErrorEnum.QA_NOT_OWNER.getDesc());
        }
        if (qa.getAnswerCount() != null && qa.getAnswerCount() > 0) {
            throw new BizException(QaErrorEnum.QA_HAS_ANSWER.getCode(),
                    QaErrorEnum.QA_HAS_ANSWER.getDesc());
        }

        if (StringUtils.hasText(form.getTitle())) {
            String title = form.getTitle().trim();
            if (title.length() < 5 || title.length() > 50) {
                throw new BizException(ResultCodeEnum.PARAM_INVALID, "问题标题长度需为 5-50 字");
            }
            qa.setTitle(title);
        }
        if (StringUtils.hasText(form.getContent())) {
            String content = form.getContent();
            if (content.length() < 10 || content.length() > 1000) {
                throw new BizException(ResultCodeEnum.PARAM_INVALID, "问题描述长度需为 10-1000 字");
            }
            qa.setContent(content);
        }
        if (form.getImageFileIds() != null) {
            if (form.getImageFileIds().size() > MAX_IMAGE_SIZE) {
                throw new BizException(ResultCodeEnum.PARAM_INVALID, "问题图片最多 " + MAX_IMAGE_SIZE + " 张");
            }
            qa.setImages(toImagesJson(resolveImageUrls(form.getImageFileIds())));
        }
        if (StringUtils.hasText(form.getFieldCode())) {
            String fieldCode = form.getFieldCode().trim();
            requireFieldCode(fieldCode);
            qa.setFieldCode(fieldCode);
        }
        if (form.getExpertId() != null) {
            qa.setExpertId(resolveExpertId(form.getExpertId()));
        }
        qa.setUpdateBy(userId);
        qaMapper.update(qa);

        return detailVo(qaId);
    }

    /* ---------------- M06-14 删除提问 ---------------- */

    @Override
    public void delete(String id) {
        Long qaId = parseId(id, "问答 ID");
        Qa qa = qaMapper.findById(qaId);
        if (qa == null) {
            throw new BizException(QaErrorEnum.QA_NOT_FOUND.getCode(),
                    QaErrorEnum.QA_NOT_FOUND.getDesc());
        }
        LoginUser user = SecurityUtils.currentUser();
        boolean admin = ROLE_ADMIN.equalsIgnoreCase(user.role());
        boolean owner = String.valueOf(qa.getAskerId()).equals(user.userId());
        if (!admin && !owner) {
            throw new BizException(QaErrorEnum.QA_NOT_OWNER.getCode(),
                    QaErrorEnum.QA_NOT_OWNER.getDesc());
        }
        qaMapper.logicDeleteAnswersByQaId(qaId);
        qaMapper.logicDelete(qaId);
    }

    /* ---------------- M06-15 关闭提问 ---------------- */

    @Override
    public void close(String id) {
        Long qaId = parseId(id, "问答 ID");
        Qa qa = qaMapper.findById(qaId);
        if (qa == null) {
            throw new BizException(QaErrorEnum.QA_NOT_FOUND.getCode(),
                    QaErrorEnum.QA_NOT_FOUND.getDesc());
        }
        Long userId = SecurityUtils.currentUserId();
        if (!userId.equals(qa.getAskerId())) {
            throw new BizException(QaErrorEnum.QA_NOT_OWNER.getCode(),
                    QaErrorEnum.QA_NOT_OWNER.getDesc());
        }
        if (Integer.valueOf(QA_CLOSED).equals(qa.getQaStatus())) {
            return; // 幂等
        }
        if (!Integer.valueOf(QA_WAITING).equals(qa.getQaStatus())
                && !Integer.valueOf(QA_REPLIED).equals(qa.getQaStatus())) {
            throw new BizException(QaErrorEnum.QA_STATUS_NOT_ALLOWED.getCode(),
                    QaErrorEnum.QA_STATUS_NOT_ALLOWED.getDesc());
        }
        qaMapper.close(qaId);
    }

    /* ---------------- M06-16 专家回复问答 ---------------- */

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AnswerVO answer(String id, QaAnswerForm form) {
        LoginUser user = SecurityUtils.currentUser();
        Long expertId = requireExpertId(user);
        Expert expert = expertMapper.findById(expertId);
        if (expert == null) {
            throw new BizException(QaErrorEnum.EXPERT_NOT_FOUND.getCode(),
                    QaErrorEnum.EXPERT_NOT_FOUND.getDesc());
        }
        if (!StringUtils.hasText(expert.getFieldCode()) || !StringUtils.hasText(expert.getIntroduction())) {
            throw new BizException(QaErrorEnum.EXPERT_PROFILE_INCOMPLETE.getCode(),
                    QaErrorEnum.EXPERT_PROFILE_INCOMPLETE.getDesc());
        }

        Long qaId = parseId(id, "问答 ID");
        Qa qa = qaMapper.findById(qaId);
        if (qa == null) {
            throw new BizException(QaErrorEnum.QA_NOT_FOUND.getCode(),
                    QaErrorEnum.QA_NOT_FOUND.getDesc());
        }
        if (Integer.valueOf(QA_CLOSED).equals(qa.getQaStatus())) {
            throw new BizException(QaErrorEnum.QA_STATUS_NOT_ALLOWED.getCode(),
                    "问答已关闭，无法继续回复");
        }
        // 数据隔离：只能回复指定给自己的问题，或本人专业领域内的公共问题
        Long assignedExpert = qa.getExpertId();
        boolean assignedToMe = assignedExpert != null && assignedExpert.equals(expertId);
        boolean publicPool = (assignedExpert == null || assignedExpert == 0L)
                && StringUtils.hasText(expert.getFieldCode())
                && qa.getFieldCode() != null
                && expert.getFieldCode().equalsIgnoreCase(qa.getFieldCode());
        if (!assignedToMe && !publicPool) {
            throw new BizException(QaErrorEnum.QA_NOT_OWNER.getCode(),
                    QaErrorEnum.QA_NOT_OWNER.getDesc());
        }

        QaAnswer answer = new QaAnswer();
        answer.setId(idGenerator.nextId());
        answer.setQaId(qaId);
        answer.setExpertId(expertId);
        answer.setContent(form.getContent());
        answer.setCreateBy(Long.valueOf(user.userId()));
        // 未被关闭才允许累加：与关闭操作形成原子互斥
        if (qaMapper.incrementAnswerCountIfOpen(qaId) == 0) {
            throw new BizException(QaErrorEnum.QA_STATUS_NOT_ALLOWED.getCode(),
                    "问答已关闭，无法继续回复");
        }
        qaMapper.insertAnswer(answer);
        qaMapper.markReplied(qaId);
        expertMapper.incrementAnsweredCount(expertId);

        return qaMapper.findAnswerById(answer.getId());
    }

    /* ---------------- M06-17 专家待回复问题 ---------------- */

    @Override
    public PageResult<QaVO> expertPending(QaExpertPageForm form) {
        QaExpertPageForm input = form == null ? new QaExpertPageForm() : form;
        Expert expert = requireExpert(SecurityUtils.currentUser());
        int pageNum = normalizePageNum(input.getPageNum());
        int pageSize = normalizePageSize(input.getPageSize());

        PageHelper.startPage(pageNum, pageSize);
        List<QaVO> list = qaMapper.expertPendingPage(expert.getId(), expert.getFieldCode(),
                trim(input.getFieldCode()));
        return toPageResult(list);
    }

    /* ---------------- M06-18 专家回复记录 ---------------- */

    @Override
    public PageResult<QaVO> expertAnswered(QaExpertPageForm form) {
        QaExpertPageForm input = form == null ? new QaExpertPageForm() : form;
        Expert expert = requireExpert(SecurityUtils.currentUser());
        int pageNum = normalizePageNum(input.getPageNum());
        int pageSize = normalizePageSize(input.getPageSize());

        PageHelper.startPage(pageNum, pageSize);
        List<QaVO> list = qaMapper.expertAnsweredPage(expert.getId());
        return toPageResult(list);
    }

    /* ---------------- 私有辅助 ---------------- */

    private PageResult<QaVO> queryPage(QaQuery query) {
        int pageNum = normalizePageNum(query.getPageNum());
        int pageSize = normalizePageSize(query.getPageSize());

        PageHelper.startPage(pageNum, pageSize);
        List<QaVO> list = qaMapper.search(query);
        return toPageResult(list);
    }

    private PageResult<QaVO> toPageResult(List<QaVO> list) {
        PageInfo<QaVO> pageInfo = new PageInfo<>(list);
        fillImages(pageInfo.getList());
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getPageNum(), pageInfo.getPageSize(),
                pageInfo.getPages(), pageInfo.getList());
    }

    private QaVO detailVo(Long qaId) {
        QaVO vo = qaMapper.findVoById(qaId);
        if (vo == null) {
            throw new BizException(QaErrorEnum.QA_NOT_FOUND.getCode(),
                    QaErrorEnum.QA_NOT_FOUND.getDesc());
        }
        Qa qa = qaMapper.findById(qaId);
        vo.setImages(parseImages(qa == null ? null : qa.getImages()));
        vo.setAnswers(qaMapper.listAnswersByQaId(qaId));
        return vo;
    }

    private void fillImages(List<QaVO> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        List<Long> ids = new ArrayList<>();
        for (QaVO vo : list) {
            ids.add(Long.valueOf(vo.getId()));
            vo.setImages(List.of());
        }
        Map<Long, String> rawImages = new HashMap<>();
        for (Qa qa : qaMapper.listImagesByIds(ids)) {
            rawImages.put(qa.getId(), qa.getImages());
        }
        for (QaVO vo : list) {
            vo.setImages(parseImages(rawImages.get(Long.valueOf(vo.getId()))));
        }
    }

    private Expert requireExpert(LoginUser user) {
        Long expertId = requireExpertId(user);
        Expert expert = expertMapper.findById(expertId);
        if (expert == null) {
            throw new BizException(QaErrorEnum.EXPERT_NOT_FOUND.getCode(),
                    QaErrorEnum.EXPERT_NOT_FOUND.getDesc());
        }
        return expert;
    }

    private Long requireExpertId(LoginUser user) {
        if (user == null || !StringUtils.hasText(user.expertId())) {
            throw new BizException(QaErrorEnum.EXPERT_NOT_FOUND.getCode(),
                    QaErrorEnum.EXPERT_NOT_FOUND.getDesc());
        }
        try {
            return Long.valueOf(user.expertId());
        } catch (NumberFormatException e) {
            throw new BizException(QaErrorEnum.EXPERT_NOT_FOUND.getCode(),
                    QaErrorEnum.EXPERT_NOT_FOUND.getDesc());
        }
    }

    private Long resolveExpertId(String expertId) {
        if (!StringUtils.hasText(expertId)) {
            return 0L;
        }
        Long id = parseId(expertId, "专家 ID");
        if (expertMapper.countById(id) == 0) {
            throw new BizException(QaErrorEnum.EXPERT_NOT_FOUND.getCode(),
                    QaErrorEnum.EXPERT_NOT_FOUND.getDesc());
        }
        return id;
    }

    /** 校验领域编码存在于字典（字典为空时放宽，便于初始化环境）。 */
    private void requireFieldCode(String fieldCode) {
        List<Dict> dicts = dictMapper.listByType(DICT_EXPERT_FIELD);
        if (dicts.isEmpty()) {
            return;
        }
        boolean exists = dicts.stream().anyMatch(d -> fieldCode.equals(d.getDictCode()));
        if (!exists) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "问题领域编码不存在");
        }
    }

    private List<String> parseImages(String json) {
        if (!StringUtils.hasText(json)) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, IMAGES_TYPE);
        } catch (JsonProcessingException e) {
            log.warn("问题图片不是合法 JSON 数组，已忽略: {}", json);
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
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "问题图片格式不正确");
        }
    }

    private int normalizePageNum(Integer pageNum) {
        return pageNum == null || pageNum < 1 ? 1 : pageNum;
    }

    private int normalizePageSize(Integer pageSize) {
        return pageSize == null || pageSize < 1 ? DEFAULT_PAGE_SIZE : Math.min(pageSize, MAX_PAGE_SIZE);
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
}
