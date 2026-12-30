package com.gdlr.mapper;

import com.gdlr.model.QUERY.AppointmentQuery;
import com.gdlr.model.VO.AppointmentVO;
import com.gdlr.model.entity.Appointment;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 专家预约表 t_appointment
 */
@Mapper
public interface AppointmentMapper {

    String VO_COLUMNS = "a.id as id, a.expert_id as expertId, e.name as expertName, e.avatar_url as expertAvatar, " +
            "a.user_id as userId, u.nickname as userName, a.phone as phone, " +
            "date_format(a.appointment_time, '%Y-%m-%d %H:%i:%s') as appointmentTime, " +
            "a.duration as duration, a.topic as topic, a.description as description, " +
            "a.appointment_status as appointmentStatus, a.handle_remark as handleRemark, " +
            "date_format(a.create_time, '%Y-%m-%d %H:%i:%s') as createdAt " +
            "from t_appointment a " +
            "left join t_expert e on e.id = a.expert_id and e.deleted = 0 " +
            "left join t_user u on u.id = a.user_id and u.deleted = 0 ";

    /**
     * 预约分页查询。分页由 Service 层 PageHelper 控制，SQL 中不写 limit。
     */
    @Select("<script>" +
            "select " + VO_COLUMNS +
            "where a.deleted = 0 " +
            "<if test='appointmentStatus != null'> and a.appointment_status = #{appointmentStatus} </if>" +
            "<if test='expertId != null and expertId != \"\"'> and a.expert_id = #{expertId} </if>" +
            "<if test='userId != null and userId != \"\"'> and a.user_id = #{userId} </if>" +
            "<if test='startTime != null and startTime != \"\"'> and a.appointment_time &gt;= #{startTime} </if>" +
            "<if test='endTime != null and endTime != \"\"'> and a.appointment_time &lt;= #{endTime} </if>" +
            "order by a.create_time desc" +
            "</script>")
    List<AppointmentVO> search(AppointmentQuery query);

    @Select("select " + VO_COLUMNS + "where a.id = #{id} and a.deleted = 0")
    AppointmentVO findVoById(@Param("id") Long id);

    @Select("select * from t_appointment where id = #{id} and deleted = 0")
    Appointment findById(@Param("id") Long id);

    @Insert("insert into t_appointment (id, expert_id, user_id, schedule_id, phone, appointment_time, duration, " +
            "topic, description, appointment_status, handle_remark, summary, create_by, create_time, update_by, " +
            "update_time, deleted) " +
            "values (#{id}, #{expertId}, #{userId}, #{scheduleId}, #{phone}, #{appointmentTime}, #{duration}, " +
            "#{topic}, #{description}, #{appointmentStatus}, #{handleRemark}, #{summary}, #{createBy}, now(), " +
            "#{updateBy}, now(), 0)")
    int insert(Appointment appointment);

    @Update("update t_appointment set schedule_id = #{scheduleId}, appointment_time = #{appointmentTime}, " +
            "duration = #{duration}, topic = #{topic}, description = #{description}, update_by = #{updateBy}, " +
            "update_time = now() where id = #{id} and deleted = 0")
    int update(Appointment appointment);

    @Update("update t_appointment set appointment_status = #{appointmentStatus}, handle_remark = #{handleRemark}, " +
            "update_by = #{updateBy}, update_time = now() where id = #{id} and deleted = 0 " +
            "and appointment_status = #{fromStatus}")
    int updateHandle(@Param("id") Long id,
                     @Param("appointmentStatus") Integer appointmentStatus,
                     @Param("fromStatus") Integer fromStatus,
                     @Param("handleRemark") String handleRemark,
                     @Param("updateBy") Long updateBy);

    @Update("update t_appointment set appointment_status = 90, handle_remark = #{reason}, " +
            "update_by = #{updateBy}, update_time = now() where id = #{id} and deleted = 0 " +
            "and appointment_status in (10, 20)")
    int cancel(@Param("id") Long id,
               @Param("reason") String reason,
               @Param("updateBy") Long updateBy);

    @Update("update t_appointment set appointment_status = 40, summary = #{summary}, " +
            "update_by = #{updateBy}, update_time = now() where id = #{id} and deleted = 0 " +
            "and appointment_status = 20")
    int updateComplete(@Param("id") Long id, @Param("summary") String summary, @Param("updateBy") Long updateBy);

    @Select("select count(*) from t_appointment where schedule_id = #{scheduleId} and deleted = 0 " +
            "and appointment_status = 10")
    int countPendingByScheduleId(@Param("scheduleId") Long scheduleId);
}
