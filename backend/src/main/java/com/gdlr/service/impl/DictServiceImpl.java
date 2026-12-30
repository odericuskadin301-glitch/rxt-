package com.gdlr.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gdlr.common.exception.BizException;
import com.gdlr.mapper.DictMapper;
import com.gdlr.model.ENUMS.ResultCodeEnum;
import com.gdlr.model.VO.DictItemVO;
import com.gdlr.model.entity.Dict;
import com.gdlr.service.DictService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * M13-04 字典查询实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DictServiceImpl implements DictService {

    private final DictMapper dictMapper;
    private final ObjectMapper objectMapper;

    @Override
    public List<DictItemVO> items(String type) {
        if (!StringUtils.hasText(type)) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "字典类型不能为空");
        }
        return dictMapper.listByType(type.trim()).stream()
                .map(this::toItem)
                .toList();
    }

    private DictItemVO toItem(Dict dict) {
        DictItemVO vo = new DictItemVO();
        vo.setCode(dict.getDictCode());
        vo.setName(dict.getDictName());
        vo.setSort(dict.getSort());
        vo.setExtra(parseExtra(dict.getExtra()));
        return vo;
    }

    /** extra 约定为 JSON，解析失败时按原始字符串返回，避免影响前端渲染。 */
    private Object parseExtra(String extra) {
        if (!StringUtils.hasText(extra)) {
            return null;
        }
        try {
            return objectMapper.readValue(extra, Object.class);
        } catch (JsonProcessingException e) {
            log.warn("字典扩展信息不是合法 JSON，已按原始文本返回: {}", extra);
            return extra;
        }
    }
}
