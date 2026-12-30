package com.gdlr.mapper;

import com.gdlr.model.VO.FinanceProgressVO;
import com.gdlr.model.entity.FinanceProgress;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 融资进度表 t_finance_progress
 */
@Mapper
public interface FinanceProgressMapper {

    @Select("select id as id, finance_id as financeId, from_status as fromStatus, to_status as toStatus, " +
            "opinion as opinion, operator_id as operatorId, operator_name as operatorName, " +
            "operator_role as operatorRole, date_format(create_time, '%Y-%m-%d %H:%i:%s') as createdAt " +
            "from t_finance_progress where finance_id = #{financeId} order by create_time asc, id asc")
    List<FinanceProgressVO> listByFinanceId(@Param("financeId") Long financeId);

    @Insert("insert into t_finance_progress (id, finance_id, from_status, to_status, opinion, operator_id, " +
            "operator_name, operator_role, create_time) " +
            "values (#{id}, #{financeId}, #{fromStatus}, #{toStatus}, #{opinion}, #{operatorId}, " +
            "#{operatorName}, #{operatorRole}, now())")
    int insert(FinanceProgress progress);
}
