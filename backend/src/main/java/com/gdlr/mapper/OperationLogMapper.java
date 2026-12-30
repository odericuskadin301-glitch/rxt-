package com.gdlr.mapper;

import com.gdlr.model.QUERY.LogQuery;
import com.gdlr.model.entity.OperationLog;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 操作日志表 t_operation_log
 */
@Mapper
public interface OperationLogMapper {

    @Insert("insert into t_operation_log (id, user_id, user_name, role, operation, method, path, ip, params, " +
            "cost_ms, result, error_msg, create_time) values (#{id}, #{userId}, #{userName}, #{role}, " +
            "#{operation}, #{method}, #{path}, #{ip}, #{params}, #{costMs}, #{result}, #{errorMsg}, now())")
    int insert(OperationLog log);

    /**
     * 日志分页查询。分页由 Service 层 PageHelper 控制。
     */
    @Select("<script>" +
            "select * from t_operation_log where 1 = 1 " +
            "<if test='keyword != null and keyword != \"\"'> and (user_name like concat('%', #{keyword}, '%') " +
            "or path like concat('%', #{keyword}, '%')) </if>" +
            "<if test='userId != null and userId != \"\"'> and user_id = #{userId} </if>" +
            "<if test='operation != null and operation != \"\"'> and operation = #{operation} </if>" +
            "<if test='result != null and result != \"\"'> and result = #{result} </if>" +
            "<if test='startTime != null and startTime != \"\"'> and create_time &gt;= #{startTime} </if>" +
            "<if test='endTime != null and endTime != \"\"'> and create_time &lt;= #{endTime} </if>" +
            "order by create_time desc, id desc" +
            "</script>")
    List<OperationLog> page(LogQuery query);
}
