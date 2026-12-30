package com.gdlr.mapper;

import com.gdlr.model.entity.Region;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 地区表 t_region
 */
@Mapper
public interface RegionMapper {

    /**
     * 查询全部启用地区，按排序值升序，Service 层组装成省市区树。
     */
    @Select("select * from t_region where status = 1 order by sort asc, id asc")
    List<Region> listEnabled();
}
