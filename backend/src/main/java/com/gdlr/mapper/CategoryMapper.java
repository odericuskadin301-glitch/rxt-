package com.gdlr.mapper;

import com.gdlr.model.entity.Category;
import com.gdlr.model.entity.CategoryAttribute;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

/**
 * 分类表 t_category 与分类属性模板表 t_category_attribute
 */
@Mapper
public interface CategoryMapper {

    /* ---------------- 分类 M02-01 ~ M02-04 ---------------- */

    /**
     * 查询商品分类（type=GOODS）。
     *
     * @param onlyEnabled true 时只返回启用状态（status=1）的分类
     */
    @Select("<script>" +
            "select * from t_category where deleted = 0 and type = 'GOODS' " +
            "<if test='onlyEnabled'> and status = 1 </if>" +
            "order by level asc, sort asc, id asc" +
            "</script>")
    List<Category> listGoodsCategories(@Param("onlyEnabled") boolean onlyEnabled);

    /**
     * 按分类类型查询分类（GOODS 商品、KNOWLEDGE 知识）。
     */
    @Select("<script>" +
            "select * from t_category where deleted = 0 and type = #{type} " +
            "<if test='onlyEnabled'> and status = 1 </if>" +
            "order by level asc, sort asc, id asc" +
            "</script>")
    List<Category> listByType(@Param("type") String type, @Param("onlyEnabled") boolean onlyEnabled);

    @Select("select * from t_category where id = #{id} and deleted = 0")
    Category findById(@Param("id") Long id);

    @Select("select count(*) from t_category where parent_id = #{parentId} and deleted = 0")
    int countChildren(@Param("parentId") Long parentId);

    @Select("select count(*) from t_goods where category_id = #{categoryId} and deleted = 0")
    int countGoods(@Param("categoryId") Long categoryId);

    /**
     * 按分类统计在售商品数量，用于分类树 goodsCount。
     */
    @Select("select category_id as categoryId, count(*) as cnt from t_goods " +
            "where deleted = 0 and goods_status = 30 and audit_status = 1 " +
            "group by category_id")
    List<Map<String, Object>> countOnSaleGroupByCategory();

    @Insert("insert into t_category (id, parent_id, name, type, level, icon_url, sort, status, " +
            "create_by, create_time, update_time) " +
            "values (#{id}, #{parentId}, #{name}, #{type}, #{level}, #{iconUrl}, #{sort}, #{status}, " +
            "#{createBy}, now(), now())")
    int insert(Category category);

    @Update("update t_category set name = #{name}, icon_url = #{iconUrl}, sort = #{sort}, " +
            "update_by = #{updateBy}, update_time = now() where id = #{id} and deleted = 0")
    int update(Category category);

    @Update("update t_category set deleted = 1, update_time = now() where id = #{id} and deleted = 0")
    int deleteById(@Param("id") Long id);

    /* ---------------- 分类属性模板 M02-05 ~ M02-06 ---------------- */

    @Select("select * from t_category_attribute " +
            "where category_id = #{categoryId} and deleted = 0 " +
            "order by sort asc, id asc")
    List<CategoryAttribute> listByCategoryId(@Param("categoryId") Long categoryId);

    /**
     * 整体覆盖保存属性模板前清空旧模板。
     * <p>唯一键 uk_attr_category_key 不含 deleted，逻辑删除后再插入相同 field_key 会冲突，故物理删除。
     */
    @Update("delete from t_category_attribute where category_id = #{categoryId}")
    int deleteAttributesByCategoryId(@Param("categoryId") Long categoryId);

    @Insert("insert into t_category_attribute (id, category_id, field_key, field_name, field_type, options, " +
            "required, sort, create_by, create_time, update_time) " +
            "values (#{id}, #{categoryId}, #{fieldKey}, #{fieldName}, #{fieldType}, #{options}, " +
            "#{required}, #{sort}, #{createBy}, now(), now())")
    int insertAttribute(CategoryAttribute attribute);
}
