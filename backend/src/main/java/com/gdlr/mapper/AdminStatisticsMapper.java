package com.gdlr.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * M12-01 平台概览统计所需的跨表计数与趋势查询。
 */
@Mapper
public interface AdminStatisticsMapper {

    @Select("select count(*) from t_user where deleted = 0")
    int countUsers();

    @Select("select count(*) from t_goods where deleted = 0")
    int countGoods();

    @Select("select count(*) from t_demand where deleted = 0")
    int countDemands();

    @Select("select count(*) from t_order where deleted = 0")
    int countOrders();

    @Select("select count(*) from t_finance_apply where deleted = 0")
    int countFinances();

    /**
     * 待办审核数量：商品、需求、知识中处于待审核状态且审核状态为待审核的记录数。
     */
    @Select("select " +
            "(select count(*) from t_goods where deleted = 0 and audit_status = 0 and goods_status = 20) + " +
            "(select count(*) from t_demand where deleted = 0 and audit_status = 0 and demand_status = 10) + " +
            "(select count(*) from t_knowledge where deleted = 0 and audit_status = 0 and knowledge_status = 20)")
    int countPendingAudit();

    @Select("select count(*) from t_order where deleted = 0 " +
            "and create_time >= #{start} and create_time < #{end}")
    int countOrdersBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Select("select coalesce(sum(amount), 0) from t_finance_apply where deleted = 0 " +
            "and create_time >= #{start} and create_time < #{end}")
    BigDecimal sumFinanceBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Select("select finance_status as status, count(*) as cnt from t_finance_apply " +
            "where deleted = 0 group by finance_status")
    List<Map<String, Object>> financeDistribution();

    @Select("select date_format(create_time, '%Y-%m-%d') as d, count(*) as cnt from t_order " +
            "where deleted = 0 and create_time >= #{start} group by d order by d asc")
    List<Map<String, Object>> orderTrend(@Param("start") LocalDateTime start);

    @Select("select date_format(create_time, '%Y-%m-%d') as d, coalesce(sum(amount), 0) as amt " +
            "from t_finance_apply where deleted = 0 and create_time >= #{start} " +
            "group by d order by d asc")
    List<Map<String, Object>> financeTrend(@Param("start") LocalDateTime start);
}
