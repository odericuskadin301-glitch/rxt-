package com.gdlr.service.impl;

import com.gdlr.common.exception.BizException;
import com.gdlr.mapper.RegionMapper;
import com.gdlr.model.ENUMS.ResultCodeEnum;
import com.gdlr.model.VO.RegionVO;
import com.gdlr.model.entity.Region;
import com.gdlr.service.RegionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * M13-05 地区树实现：一次取全部启用地区，在内存中组装三级树。
 */
@Service
@RequiredArgsConstructor
public class RegionServiceImpl implements RegionService {

    private final RegionMapper regionMapper;

    @Override
    public List<RegionVO> tree(String parentId) {
        List<Region> all = regionMapper.listEnabled();

        Map<Long, RegionVO> nodes = new LinkedHashMap<>();
        for (Region region : all) {
            nodes.put(region.getId(), toVO(region));
        }

        List<RegionVO> roots = new ArrayList<>();
        for (Region region : all) {
            RegionVO node = nodes.get(region.getId());
            RegionVO parent = region.getParentId() == null ? null : nodes.get(region.getParentId());
            if (parent == null || parent == node) {
                roots.add(node);
            } else {
                parent.getChildren().add(node);
            }
        }

        if (!StringUtils.hasText(parentId) || "0".equals(parentId.trim())) {
            return roots;
        }
        RegionVO node = nodes.get(parseId(parentId));
        return node == null ? List.of() : node.getChildren();
    }

    private RegionVO toVO(Region region) {
        RegionVO vo = new RegionVO();
        vo.setId(String.valueOf(region.getId()));
        vo.setName(region.getName());
        vo.setLevel(region.getLevel());
        vo.setParentId(region.getParentId() == null ? null : String.valueOf(region.getParentId()));
        vo.setChildren(new ArrayList<>());
        return vo;
    }

    private Long parseId(String id) {
        try {
            return Long.valueOf(id.trim());
        } catch (NumberFormatException e) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "父级地区编码不合法");
        }
    }
}
