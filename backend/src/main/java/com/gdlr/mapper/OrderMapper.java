package com.gdlr.mapper;

import com.gdlr.model.QUERY.OrderQuery;
import com.gdlr.model.VO.OrderItemVO;
import com.gdlr.model.VO.OrderVO;
import com.gdlr.model.entity.Order;
import com.gdlr.model.entity.OrderItem;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

/**
 * 订单表 t_order 与订单明细表 t_order_item
 */
@Mapper
public interface OrderMapper {

    String VO_COLUMNS = "o.id as id, o.order_no as orderNo, o.buyer_id as buyerId, bu.nickname as buyerName, " +
            "o.seller_id as sellerId, se.nickname as sellerName, o.total_amount as totalAmount, " +
            "o.pay_amount as payAmount, o.pay_type as payType, o.order_status as orderStatus, " +
            "o.receiver as receiver, o.receiver_phone as receiverPhone, o.receiver_address as receiverAddress, " +
            "o.remark as remark, o.logistics_no as logisticsNo, " +
            "date_format(o.paid_at, '%Y-%m-%d %H:%i:%s') as paidAt, " +
            "date_format(o.delivered_at, '%Y-%m-%d %H:%i:%s') as deliveredAt, " +
            "date_format(o.received_at, '%Y-%m-%d %H:%i:%s') as receivedAt, " +
            "date_format(o.create_time, '%Y-%m-%d %H:%i:%s') as createdAt " +
            "from t_order o " +
            "left join t_user bu on bu.id = o.buyer_id and bu.deleted = 0 " +
            "left join t_user se on se.id = o.seller_id and se.deleted = 0 ";

    /**
     * 订单分页查询。分页由 Service 层 PageHelper 控制，SQL 中不写 limit。
     * <p>items 由 Service 批量回填。
     */
    @Select("<script>" +
            "select " + VO_COLUMNS +
            "where o.deleted = 0 " +
            "<if test='orderNo != null and orderNo != \"\"'> and o.order_no like concat('%', #{orderNo}, '%') </if>" +
            "<if test='orderStatus != null'> and o.order_status = #{orderStatus} </if>" +
            "<if test='statuses != null and statuses.size() > 0'> and o.order_status in " +
            "<foreach collection='statuses' item='st' open='(' separator=',' close=')'>#{st}</foreach> </if>" +
            "<if test='buyerId != null and buyerId != \"\"'> and o.buyer_id = #{buyerId} </if>" +
            "<if test='sellerId != null and sellerId != \"\"'> and o.seller_id = #{sellerId} </if>" +
            "<if test='startTime != null and startTime != \"\"'> and o.create_time &gt;= #{startTime} </if>" +
            "<if test='endTime != null and endTime != \"\"'> and o.create_time &lt;= #{endTime} </if>" +
            "order by o.create_time desc" +
            "</script>")
    List<OrderVO> search(OrderQuery query);

    @Select("select " + VO_COLUMNS + "where o.id = #{id} and o.deleted = 0")
    OrderVO findVoById(@Param("id") Long id);

    @Select("select * from t_order where id = #{id} and deleted = 0")
    Order findById(@Param("id") Long id);

    @Insert("insert into t_order (id, order_no, buyer_id, seller_id, total_amount, pay_amount, pay_type, " +
            "order_status, receiver, receiver_phone, receiver_address, remark, logistics_no, paid_at, delivered_at, " +
            "received_at, cancel_reason, create_by, create_time, update_by, update_time, deleted) " +
            "values (#{id}, #{orderNo}, #{buyerId}, #{sellerId}, #{totalAmount}, #{payAmount}, #{payType}, " +
            "#{orderStatus}, #{receiver}, #{receiverPhone}, #{receiverAddress}, #{remark}, #{logisticsNo}, " +
            "#{paidAt}, #{deliveredAt}, #{receivedAt}, #{cancelReason}, #{createBy}, now(), #{updateBy}, now(), 0)")
    int insert(Order order);

    @Update("update t_order set order_status = 20, pay_type = #{payType}, paid_at = now(), " +
            "update_by = #{updateBy}, update_time = now() where id = #{id} and deleted = 0 " +
            "and order_status = 10")
    int updatePaid(@Param("id") Long id, @Param("payType") Integer payType, @Param("updateBy") Long updateBy);

    @Update("update t_order set order_status = 30, logistics_no = #{logisticsNo}, delivered_at = now(), " +
            "update_by = #{updateBy}, update_time = now() where id = #{id} and deleted = 0 " +
            "and order_status = 20")
    int updateDelivered(@Param("id") Long id, @Param("logisticsNo") String logisticsNo, @Param("updateBy") Long updateBy);

    @Update("update t_order set order_status = 40, received_at = now(), " +
            "update_by = #{updateBy}, update_time = now() where id = #{id} and deleted = 0 " +
            "and order_status = 30")
    int updateReceived(@Param("id") Long id, @Param("updateBy") Long updateBy);

    @Update("update t_order set order_status = 40, update_by = #{updateBy}, update_time = now() " +
            "where id = #{id} and deleted = 0 and order_status = 30")
    int updateCompleted(@Param("id") Long id, @Param("updateBy") Long updateBy);

    @Update("update t_order set order_status = 90, cancel_reason = #{reason}, " +
            "update_by = #{updateBy}, update_time = now() where id = #{id} and deleted = 0 " +
            "and order_status in (10, 20)")
    int updateCancelled(@Param("id") Long id, @Param("reason") String reason, @Param("updateBy") Long updateBy);

    /**
     * 按状态统计买家订单数量。
     */
    @Select("select order_status as status, count(*) as cnt from t_order " +
            "where deleted = 0 and buyer_id = #{userId} group by order_status")
    List<Map<String, Object>> countByBuyer(@Param("userId") Long userId);

    /**
     * 按状态统计卖家订单数量。
     */
    @Select("select order_status as status, count(*) as cnt from t_order " +
            "where deleted = 0 and seller_id = #{userId} group by order_status")
    List<Map<String, Object>> countBySeller(@Param("userId") Long userId);

    /* ---------------- 订单明细 ---------------- */

    @Insert("insert into t_order_item (id, order_id, goods_id, title, cover_url, price, quantity, amount, " +
            "create_by, create_time, update_time, deleted) " +
            "values (#{id}, #{orderId}, #{goodsId}, #{title}, #{coverUrl}, #{price}, #{quantity}, #{amount}, " +
            "#{createBy}, now(), now(), 0)")
    int insertItem(OrderItem item);

    @Select("select id as id, order_id as orderId, goods_id as goodsId, title as title, " +
            "cover_url as coverUrl, price as price, quantity as quantity, amount as amount " +
            "from t_order_item where order_id = #{orderId} and deleted = 0 order by id asc")
    List<OrderItemVO> listItemsByOrderId(@Param("orderId") Long orderId);

    @Select("<script>" +
            "select id as id, order_id as orderId, goods_id as goodsId, title as title, " +
            "cover_url as coverUrl, price as price, quantity as quantity, amount as amount " +
            "from t_order_item where deleted = 0 and order_id in " +
            "<foreach collection='orderIds' item='oid' open='(' separator=',' close=')'>#{oid}</foreach>" +
            " order by id asc" +
            "</script>")
    List<OrderItemVO> listItemsByOrderIds(@Param("orderIds") List<Long> orderIds);
}
