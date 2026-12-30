package com.gdlr.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.gdlr.common.api.PageResult;
import com.gdlr.common.exception.BizException;
import com.gdlr.mapper.DictMapper;
import com.gdlr.mapper.ExpertMapper;
import com.gdlr.mapper.FileInfoMapper;
import com.gdlr.model.DTO.ExpertModForm;
import com.gdlr.model.DTO.ExpertPageForm;
import com.gdlr.model.DTO.ExpertSearchForm;
import com.gdlr.model.ENUMS.QaErrorEnum;
import com.gdlr.model.ENUMS.ResultCodeEnum;
import com.gdlr.model.QUERY.ExpertQuery;
import com.gdlr.model.VO.DictItemVO;
import com.gdlr.model.VO.ExpertVO;
import com.gdlr.model.entity.Dict;
import com.gdlr.model.entity.Expert;
import com.gdlr.model.entity.FileInfo;
import com.gdlr.security.LoginUser;
import com.gdlr.security.SecurityUtils;
import com.gdlr.service.ExpertService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * M06 专家资料实现：M06-01 ~ M06-06。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExpertServiceImpl implements ExpertService {

    private static final String DICT_EXPERT_FIELD = "EXPERT_FIELD";
    private static final String DEFAULT_SERVICE_MODES = "ONLINE,OFFLINE";
    private static final int STATUS_ENABLED = 1;
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;

    private final ExpertMapper expertMapper;
    private final DictMapper dictMapper;
    private final FileInfoMapper fileInfoMapper;

    /* ---------------- M06-01 专家分页查询 ---------------- */

    @Override
    public PageResult<ExpertVO> page(ExpertPageForm form) {
        ExpertPageForm input = form == null ? new ExpertPageForm() : form;
        ExpertQuery query = new ExpertQuery();
        query.setPageNum(input.getPageNum());
        query.setPageSize(input.getPageSize());
        query.setStatus(STATUS_ENABLED);
        query.setFieldCode(trim(input.getFieldCode()));
        query.setSort(input.getSort());
        return queryPage(query);
    }

    /* ---------------- M06-02 专家条件查询 ---------------- */

    @Override
    public PageResult<ExpertVO> search(ExpertSearchForm form) {
        ExpertSearchForm input = form == null ? new ExpertSearchForm() : form;
        ExpertQuery query = new ExpertQuery();
        query.setPageNum(input.getPageNum());
        query.setPageSize(input.getPageSize());
        query.setStatus(STATUS_ENABLED);
        query.setKeyword(trim(input.getKeyword()));
        query.setFieldCode(trim(input.getFieldCode()));
        query.setProvince(trim(input.getProvince()));
        query.setSort("default");
        return queryPage(query);
    }

    /* ---------------- M06-03 专家详情 ---------------- */

    @Override
    public ExpertVO detail(String id) {
        Long expertId = parseId(id, "专家 ID");
        Expert expert = expertMapper.findById(expertId);
        if (expert == null) {
            throw new BizException(QaErrorEnum.EXPERT_NOT_FOUND.getCode(),
                    QaErrorEnum.EXPERT_NOT_FOUND.getDesc());
        }
        ExpertVO vo = expertMapper.findVoById(expertId);
        if (vo == null) {
            throw new BizException(QaErrorEnum.EXPERT_NOT_FOUND.getCode(),
                    QaErrorEnum.EXPERT_NOT_FOUND.getDesc());
        }
        vo.setServiceModes(parseServiceModes(expert.getServiceModes()));
        return vo;
    }

    /* ---------------- M06-04 专家领域字典 ---------------- */

    @Override
    public List<DictItemVO> fields() {
        return dictMapper.listByType(DICT_EXPERT_FIELD).stream()
                .map(dict -> new DictItemVO(dict.getDictCode(), dict.getDictName(), dict.getSort(), dict.getExtra()))
                .toList();
    }

    /* ---------------- M06-05 查询我的专家资料 ---------------- */

    @Override
    public ExpertVO myProfile() {
        Long expertId = requireExpertId(SecurityUtils.currentUser());
        Expert expert = expertMapper.findById(expertId);
        if (expert == null) {
            throw new BizException(QaErrorEnum.EXPERT_NOT_FOUND.getCode(),
                    QaErrorEnum.EXPERT_NOT_FOUND.getDesc());
        }
        ExpertVO vo = expertMapper.findVoById(expertId);
        if (vo == null) {
            throw new BizException(QaErrorEnum.EXPERT_NOT_FOUND.getCode(),
                    QaErrorEnum.EXPERT_NOT_FOUND.getDesc());
        }
        vo.setServiceModes(parseServiceModes(expert.getServiceModes()));
        return vo;
    }

    /* ---------------- M06-06 修改我的专家资料 ---------------- */

    @Override
    public ExpertVO modProfile(ExpertModForm form) {
        LoginUser user = SecurityUtils.currentUser();
        Long expertId = requireExpertId(user);
        Expert expert = expertMapper.findById(expertId);
        if (expert == null) {
            throw new BizException(QaErrorEnum.EXPERT_NOT_FOUND.getCode(),
                    QaErrorEnum.EXPERT_NOT_FOUND.getDesc());
        }
        if (!StringUtils.hasText(form.getFieldCode()) || !StringUtils.hasText(form.getIntroduction())) {
            throw new BizException(QaErrorEnum.EXPERT_PROFILE_INCOMPLETE.getCode(),
                    QaErrorEnum.EXPERT_PROFILE_INCOMPLETE.getDesc());
        }
        requireFieldCode(form.getFieldCode());

        expert.setName(form.getName().trim());
        expert.setFieldCode(form.getFieldCode().trim());
        expert.setTitle(trim(form.getTitle()));
        expert.setOrganization(trim(form.getOrganization()));
        expert.setProvince(trim(form.getProvince()));
        expert.setCity(trim(form.getCity()));
        expert.setIntroduction(form.getIntroduction());
        if (form.getServiceModes() != null) {
            // service_modes 为 NOT NULL：清空时回落到默认值，避免写入 NULL
            expert.setServiceModes(joinServiceModes(form.getServiceModes()));
        }
        if (StringUtils.hasText(form.getAvatarFileId())) {
            expert.setAvatarUrl(resolveFileUrl(form.getAvatarFileId()));
        }
        expert.setUpdateBy(Long.valueOf(user.userId()));
        expertMapper.updateProfile(expert);

        ExpertVO vo = expertMapper.findVoById(expertId);
        if (vo == null) {
            throw new BizException(QaErrorEnum.EXPERT_NOT_FOUND.getCode(),
                    QaErrorEnum.EXPERT_NOT_FOUND.getDesc());
        }
        vo.setServiceModes(parseServiceModes(expert.getServiceModes()));
        return vo;
    }

    /* ---------------- 私有辅助 ---------------- */

    private PageResult<ExpertVO> queryPage(ExpertQuery query) {
        int pageNum = query.getPageNum() == null || query.getPageNum() < 1 ? 1 : query.getPageNum();
        int pageSize = query.getPageSize() == null || query.getPageSize() < 1
                ? DEFAULT_PAGE_SIZE
                : Math.min(query.getPageSize(), MAX_PAGE_SIZE);

        PageHelper.startPage(pageNum, pageSize);
        List<ExpertVO> list = expertMapper.search(query);
        PageInfo<ExpertVO> pageInfo = new PageInfo<>(list);
        fillServiceModes(pageInfo.getList());

        return new PageResult<>(pageInfo.getTotal(), pageInfo.getPageNum(), pageInfo.getPageSize(),
                pageInfo.getPages(), pageInfo.getList());
    }

    private void fillServiceModes(List<ExpertVO> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        List<Long> ids = new ArrayList<>();
        for (ExpertVO vo : list) {
            ids.add(Long.valueOf(vo.getId()));
            vo.setServiceModes(List.of());
        }
        Map<Long, String> modes = new HashMap<>();
        for (Expert expert : expertMapper.listServiceModesByIds(ids)) {
            modes.put(expert.getId(), expert.getServiceModes());
        }
        for (ExpertVO vo : list) {
            vo.setServiceModes(parseServiceModes(modes.get(Long.valueOf(vo.getId()))));
        }
    }

    private List<String> parseServiceModes(String raw) {
        if (!StringUtils.hasText(raw)) {
            return List.of();
        }
        return Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .toList();
    }

    private String joinServiceModes(List<String> modes) {
        if (modes == null || modes.isEmpty()) {
            return DEFAULT_SERVICE_MODES;
        }
        return modes.stream().filter(StringUtils::hasText).map(String::trim)
                .reduce((a, b) -> a + "," + b).orElse(DEFAULT_SERVICE_MODES);
    }

    /** 校验领域编码存在于字典（字典为空时放宽，便于初始化环境）。 */
    private void requireFieldCode(String fieldCode) {
        List<Dict> dicts = dictMapper.listByType(DICT_EXPERT_FIELD);
        if (dicts.isEmpty()) {
            return;
        }
        boolean exists = dicts.stream().anyMatch(d -> fieldCode.trim().equals(d.getDictCode()));
        if (!exists) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "专业领域编码不存在");
        }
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

    private String resolveFileUrl(String fileId) {
        FileInfo file = fileInfoMapper.findById(parseId(fileId, "文件 ID"));
        if (file == null) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "文件不存在");
        }
        return file.getUrl();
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
