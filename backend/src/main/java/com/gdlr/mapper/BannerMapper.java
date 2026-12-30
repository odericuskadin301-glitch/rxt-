package com.gdlr.mapper;

import com.gdlr.model.entity.Banner;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 轮播图表 t_banner
 */
@Mapper
public interface BannerMapper {

    /**
     * 首页轮播图：仅启用状态，按排序值升序。
     */
    @Select("select * from t_banner where status = 1 and deleted = 0 order by sort asc, id asc limit #{limit}")
    List<Banner> listEnabled(@Param("limit") int limit);
}
