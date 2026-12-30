package com.gdlr.mapper;

import com.gdlr.model.VO.CartItemVO;
import com.gdlr.model.entity.CartItem;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 购物车表 t_cart_item
 */
@Mapper
public interface CartItemMapper {

    String VO_COLUMNS = "c.id as id, c.goods_id as goodsId, g.title as title, g.cover_url as coverUrl, " +
            "g.price as price, g.unit as unit, g.stock as stock, c.quantity as quantity, c.checked as checked, " +
            "g.seller_id as sellerId, u.nickname as sellerName, " +
            "case when g.id is null or g.goods_status <> 30 or g.audit_status <> 1 then 0 else 1 end as valid, " +
            "case when g.id is null then '商品已删除' " +
            "when g.goods_status <> 30 or g.audit_status <> 1 then '商品已下架' " +
            "else null end as invalidReason " +
            "from t_cart_item c " +
            "left join t_goods g on g.id = c.goods_id and g.deleted = 0 " +
            "left join t_user u on u.id = g.seller_id and u.deleted = 0 ";

    /**
     * M08-02：当前用户全部购物车项（含失效），按卖家分组排序。
     */
    @Select("select " + VO_COLUMNS +
            "where c.deleted = 0 and c.user_id = #{userId} " +
            "order by g.seller_id asc, c.create_time desc")
    List<CartItemVO> listByUser(@Param("userId") Long userId);

    @Select("select " + VO_COLUMNS + "where c.id = #{id} and c.deleted = 0")
    CartItemVO findVoById(@Param("id") Long id);

    @Select("select * from t_cart_item where id = #{id} and deleted = 0")
    CartItem findById(@Param("id") Long id);

    @Select("select * from t_cart_item where user_id = #{userId} and goods_id = #{goodsId} and deleted = 0 limit 1")
    CartItem findByUserAndGoods(@Param("userId") Long userId, @Param("goodsId") Long goodsId);

    /**
     * 包含已逻辑删除的记录：唯一键 uk_cart_user_goods 不含 deleted，重新加入购物车时需复用旧行。
     */
    @Select("select * from t_cart_item where user_id = #{userId} and goods_id = #{goodsId} " +
            "order by id desc limit 1")
    CartItem findAnyByUserAndGoods(@Param("userId") Long userId, @Param("goodsId") Long goodsId);

    @Update("update t_cart_item set quantity = #{quantity}, checked = 1, deleted = 0, " +
            "update_by = #{updateBy}, update_time = now() where id = #{id}")
    int restore(@Param("id") Long id, @Param("quantity") Integer quantity, @Param("updateBy") Long updateBy);

    /**
     * 下单时取购物车勾选且商品仍有效的项。
     */
    @Select("select c.* from t_cart_item c " +
            "join t_goods g on g.id = c.goods_id and g.deleted = 0 " +
            "where c.user_id = #{userId} and c.checked = 1 and c.deleted = 0 " +
            "and g.goods_status = 30 and g.audit_status = 1 order by c.create_time asc")
    List<CartItem> listCheckedByUser(@Param("userId") Long userId);

    /**
     * M08-03：有效商品总件数（数量求和）。
     */
    @Select("select coalesce(sum(c.quantity), 0) from t_cart_item c " +
            "join t_goods g on g.id = c.goods_id and g.deleted = 0 " +
            "where c.deleted = 0 and c.user_id = #{userId} and g.goods_status = 30 and g.audit_status = 1")
    int countValidQuantity(@Param("userId") Long userId);

    @Select("<script>" +
            "select count(*) from t_cart_item where deleted = 0 and user_id = #{userId} and id in " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>#{id}</foreach>" +
            "</script>")
    int countOwnedByIds(@Param("userId") Long userId, @Param("ids") List<Long> ids);

    @Insert("insert into t_cart_item (id, user_id, goods_id, quantity, checked, create_by, create_time, " +
            "update_by, update_time, deleted) " +
            "values (#{id}, #{userId}, #{goodsId}, #{quantity}, #{checked}, #{createBy}, now(), #{updateBy}, now(), 0)")
    int insert(CartItem cartItem);

    @Update("update t_cart_item set quantity = #{quantity}, update_by = #{updateBy}, update_time = now() " +
            "where id = #{id} and deleted = 0")
    int updateQuantity(@Param("id") Long id, @Param("quantity") Integer quantity, @Param("updateBy") Long updateBy);

    @Update("update t_cart_item set checked = #{checked}, update_by = #{updateBy}, update_time = now() " +
            "where id = #{id} and deleted = 0")
    int updateChecked(@Param("id") Long id, @Param("checked") Integer checked, @Param("updateBy") Long updateBy);

    @Update("update t_cart_item set deleted = 1, update_time = now() where id = #{id} and deleted = 0")
    int logicDelete(@Param("id") Long id);

    @Update("<script>" +
            "update t_cart_item set deleted = 1, update_time = now() " +
            "where deleted = 0 and user_id = #{userId} and id in " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>#{id}</foreach>" +
            "</script>")
    int logicDeleteByUserAndIds(@Param("userId") Long userId, @Param("ids") List<Long> ids);

    @Update("update t_cart_item set deleted = 1, update_time = now() where deleted = 0 and user_id = #{userId}")
    int logicDeleteAllByUser(@Param("userId") Long userId);
}
