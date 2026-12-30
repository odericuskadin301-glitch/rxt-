package com.gdlr.mapper;

import com.gdlr.model.QUERY.GoodsQuery;
import com.gdlr.model.VO.GoodsVO;
import com.gdlr.model.entity.Goods;
import com.gdlr.model.entity.GoodsImage;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 商品表 t_goods 与商品图片表 t_goods_image
 */
@Mapper
public interface GoodsMapper {

    String VO_COLUMNS = "g.id as id, g.title as title, g.category_id as categoryId, c.name as categoryName, " +
            "g.cover_url as coverUrl, g.price as price, g.unit as unit, g.stock as stock, g.origin as origin, " +
            "g.description as description, g.goods_status as goodsStatus, g.audit_status as auditStatus, " +
            "g.audit_remark as auditRemark, g.view_count as viewCount, g.seller_id as sellerId, " +
            "u.nickname as sellerName, u.avatar_url as sellerAvatar, " +
            "date_format(g.create_time, '%Y-%m-%d %H:%i:%s') as createdAt, " +
            "date_format(g.update_time, '%Y-%m-%d %H:%i:%s') as updatedAt " +
            "from t_goods g " +
            "left join t_category c on c.id = g.category_id and c.deleted = 0 " +
            "left join t_user u on u.id = g.seller_id and u.deleted = 0 ";

    /**
     * 商品分页/条件查询。分页由 Service 层的 PageHelper 控制，SQL 中不写 limit。
     * <p>M02-07、M02-08、M02-11、M02-12、M02-18 共用。
     */
    @Select("<script>" +
            "select " + VO_COLUMNS +
            "where g.deleted = 0 " +
            "<if test='publicOnly != null and publicOnly'> and g.goods_status = 30 and g.audit_status = 1 </if>" +
            "<if test='sellerId != null and sellerId != \"\"'> and g.seller_id = #{sellerId} </if>" +
            "<if test='goodsStatus != null'> and g.goods_status = #{goodsStatus} </if>" +
            "<if test='auditStatus != null'> and g.audit_status = #{auditStatus} </if>" +
            "<if test='categoryIds != null and categoryIds.size() > 0'> and g.category_id in " +
            "<foreach collection='categoryIds' item='cid' open='(' separator=',' close=')'>#{cid}</foreach> </if>" +
            "<if test='keyword != null and keyword != \"\"'> and (g.title like concat('%', #{keyword}, '%') " +
            "or g.description like concat('%', #{keyword}, '%') or g.origin like concat('%', #{keyword}, '%')) </if>" +
            "<if test='minPrice != null'> and g.price &gt;= #{minPrice} </if>" +
            "<if test='maxPrice != null'> and g.price &lt;= #{maxPrice} </if>" +
            "<if test='origin != null and origin != \"\"'> and g.origin like concat('%', #{origin}, '%') </if>" +
            "<if test='startTime != null and startTime != \"\"'> and g.create_time &gt;= #{startTime} </if>" +
            "<if test='endTime != null and endTime != \"\"'> and g.create_time &lt;= #{endTime} </if>" +
            "<choose>" +
            "<when test=\"sort == 'priceAsc' or sort == 'price_asc'\">order by g.price asc</when>" +
            "<when test=\"sort == 'priceDesc' or sort == 'price_desc'\">order by g.price desc</when>" +
            "<when test=\"sort == 'hot'\">order by g.view_count desc, g.create_time desc</when>" +
            "<otherwise>order by g.create_time desc</otherwise>" +
            "</choose>" +
            "</script>")
    List<GoodsVO> search(GoodsQuery query);

    /**
     * 商品详情视图（不含 attributes 与 images，由 Service 填充）。
     */
    @Select("select " + VO_COLUMNS + "where g.id = #{id} and g.deleted = 0")
    GoodsVO findVoById(@Param("id") Long id);

    /**
     * 推荐商品：hot 热度、latest 最新、category 同类。
     */
    @Select("<script>" +
            "select " + VO_COLUMNS +
            "where g.deleted = 0 and g.goods_status = 30 and g.audit_status = 1 " +
            "<if test='categoryIds != null and categoryIds.size() > 0'> and g.category_id in " +
            "<foreach collection='categoryIds' item='cid' open='(' separator=',' close=')'>#{cid}</foreach> </if>" +
            "<choose>" +
            "<when test=\"type == 'hot'\">order by g.view_count desc, g.create_time desc</when>" +
            "<otherwise>order by g.create_time desc</otherwise>" +
            "</choose> " +
            "limit #{limit}" +
            "</script>")
    List<GoodsVO> recommend(@Param("type") String type,
                            @Param("categoryIds") List<Long> categoryIds,
                            @Param("limit") int limit);

    @Select("select * from t_goods where id = #{id} and deleted = 0")
    Goods findById(@Param("id") Long id);

    /**
     * 批量查询商品扩展属性文本，供列表接口回填 attributes。
     */
    @Select("<script>" +
            "select id, attributes from t_goods where deleted = 0 and id in " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>#{id}</foreach>" +
            "</script>")
    List<Goods> listAttributesByIds(@Param("ids") List<Long> ids);

    /* ---------------- 商品图片 ---------------- */

    @Select("select * from t_goods_image where goods_id = #{goodsId} and deleted = 0 " +
            "order by sort asc, id asc")
    List<GoodsImage> listImages(@Param("goodsId") Long goodsId);

    @Select("<script>" +
            "select * from t_goods_image where deleted = 0 and goods_id in " +
            "<foreach collection='goodsIds' item='gid' open='(' separator=',' close=')'>#{gid}</foreach>" +
            " order by sort asc, id asc" +
            "</script>")
    List<GoodsImage> listImagesByGoodsIds(@Param("goodsIds") List<Long> goodsIds);

    @Insert("insert into t_goods_image (id, goods_id, url, sort, create_by, create_time, update_time) " +
            "values (#{id}, #{goodsId}, #{url}, #{sort}, #{createBy}, now(), now())")
    int insertImage(GoodsImage image);

    @Update("update t_goods_image set deleted = 1, update_time = now() where goods_id = #{goodsId} and deleted = 0")
    int deleteImagesByGoodsId(@Param("goodsId") Long goodsId);

    /* ---------------- 商品维护 ---------------- */

    @Insert("insert into t_goods (id, title, category_id, cover_url, price, unit, stock, origin, description, " +
            "attributes, goods_status, audit_status, audit_remark, audit_by, audit_time, view_count, seller_id, " +
            "create_by, create_time, update_by, update_time, deleted) " +
            "values (#{id}, #{title}, #{categoryId}, #{coverUrl}, #{price}, #{unit}, #{stock}, #{origin}, #{description}, " +
            "#{attributes}, #{goodsStatus}, #{auditStatus}, #{auditRemark}, #{auditBy}, #{auditTime}, 0, #{sellerId}, " +
            "#{createBy}, now(), #{updateBy}, now(), 0)")
    int insert(Goods goods);

    /**
     * 修改商品。stock 为空时不更新，避免用读取时的旧库存覆盖并发下单已扣减的库存。
     */
    @Update("<script>update t_goods set title = #{title}, category_id = #{categoryId}, cover_url = #{coverUrl}, " +
            "price = #{price}, unit = #{unit}, " +
            "<if test='stock != null'>stock = #{stock}, </if>" +
            "origin = #{origin}, description = #{description}, " +
            "attributes = #{attributes}, goods_status = #{goodsStatus}, audit_status = #{auditStatus}, " +
            "audit_remark = #{auditRemark}, audit_by = #{auditBy}, audit_time = #{auditTime}, " +
            "update_by = #{updateBy}, update_time = now() where id = #{id} and deleted = 0</script>")
    int update(Goods goods);

    @Update("update t_goods set goods_status = #{goodsStatus}, update_by = #{updateBy}, update_time = now() " +
            "where id = #{id} and deleted = 0")
    int updateStatus(@Param("id") Long id, @Param("goodsStatus") Integer goodsStatus, @Param("updateBy") Long updateBy);

    @Update("update t_goods set audit_status = #{auditStatus}, goods_status = #{goodsStatus}, " +
            "audit_remark = #{auditRemark}, audit_by = #{auditBy}, audit_time = now(), update_time = now() " +
            "where id = #{id} and deleted = 0")
    int updateAudit(@Param("id") Long id,
                    @Param("auditStatus") Integer auditStatus,
                    @Param("goodsStatus") Integer goodsStatus,
                    @Param("auditRemark") String auditRemark,
                    @Param("auditBy") Long auditBy);

    @Update("update t_goods set stock = #{stock}, update_by = #{updateBy}, update_time = now() " +
            "where id = #{id} and deleted = 0")
    int updateStock(@Param("id") Long id, @Param("stock") Integer stock, @Param("updateBy") Long updateBy);

    /**
     * 增量调整库存；SQL 内计算避免并发丢失更新，返回 0 表示库存会变为负数。
     */
    @Update("update t_goods set stock = stock + #{delta}, update_by = #{updateBy}, update_time = now() " +
            "where id = #{id} and deleted = 0 and stock + #{delta} >= 0")
    int increaseStock(@Param("id") Long id, @Param("delta") Integer delta, @Param("updateBy") Long updateBy);

    @Update("update t_goods set view_count = view_count + 1 where id = #{id} and deleted = 0")
    int increaseViewCount(@Param("id") Long id);

    /**
     * 下单扣减库存；返回 0 表示库存不足。
     */
    @Update("update t_goods set stock = stock - #{quantity}, update_time = now() " +
            "where id = #{id} and deleted = 0 and stock >= #{quantity}")
    int deductStock(@Param("id") Long id, @Param("quantity") Integer quantity);

    /**
     * 取消订单回滚库存。
     */
    @Update("update t_goods set stock = stock + #{quantity}, update_time = now() " +
            "where id = #{id} and deleted = 0")
    int restoreStock(@Param("id") Long id, @Param("quantity") Integer quantity);

    @Update("update t_goods set deleted = 1, update_time = now() where id = #{id} and deleted = 0")
    int logicDelete(@Param("id") Long id);

    /**
     * 统计商品关联的未完成订单数量（待支付 10、待发货 20、待收货 30）。
     */
    @Select("select count(*) from t_order_item oi " +
            "join t_order o on o.id = oi.order_id and o.deleted = 0 " +
            "where oi.goods_id = #{goodsId} and oi.deleted = 0 and o.order_status in (10, 20, 30)")
    int countUnfinishedOrders(@Param("goodsId") Long goodsId);
}
