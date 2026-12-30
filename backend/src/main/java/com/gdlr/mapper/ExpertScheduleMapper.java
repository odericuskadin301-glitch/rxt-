package com.gdlr.mapper;

import com.gdlr.model.VO.ScheduleVO;
import com.gdlr.model.entity.ExpertSchedule;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * 专家可预约时段表 t_expert_schedule
 */
@Mapper
public interface ExpertScheduleMapper {

    String VO_COLUMNS = "s.id as id, s.expert_id as expertId, " +
            "date_format(s.schedule_date, '%Y-%m-%d') as date, " +
            "time_format(s.start_time, '%H:%i') as startTime, " +
            "time_format(s.end_time, '%H:%i') as endTime, " +
            "s.capacity as capacity, s.booked as booked, s.status as status " +
            "from t_expert_schedule s ";

    /**
     * M07-01：未来一段时间内可预约且未约满的时段。
     */
    @Select("<script>" +
            "select " + VO_COLUMNS +
            "where s.deleted = 0 and s.expert_id = #{expertId} and s.status = 1 and s.booked &lt; s.capacity " +
            "and s.schedule_date &gt;= #{fromDate} and s.schedule_date &lt;= #{toDate} " +
            "<if test='date != null and date != \"\"'> and s.schedule_date = #{date} </if>" +
            "order by s.schedule_date asc, s.start_time asc" +
            "</script>")
    List<ScheduleVO> listAvailable(@Param("expertId") Long expertId,
                                   @Param("fromDate") LocalDate fromDate,
                                   @Param("toDate") LocalDate toDate,
                                   @Param("date") String date);

    @Select("select * from t_expert_schedule where id = #{id} and deleted = 0")
    ExpertSchedule findById(@Param("id") Long id);

    /**
     * 按唯一键槽位查询，包含已逻辑删除的记录：唯一键 uk_schedule_slot 不含 deleted，
     * 删除后重建同一开始时间需要复用旧行，否则插入冲突。
     */
    @Select("select * from t_expert_schedule where expert_id = #{expertId} " +
            "and schedule_date = #{scheduleDate} and start_time = #{startTime} order by id desc limit 1")
    ExpertSchedule findAnyBySlot(@Param("expertId") Long expertId,
                                 @Param("scheduleDate") LocalDate scheduleDate,
                                 @Param("startTime") LocalTime startTime);

    @Update("update t_expert_schedule set end_time = #{endTime}, capacity = #{capacity}, status = 1, " +
            "booked = 0, deleted = 0, update_by = #{updateBy}, update_time = now() where id = #{id}")
    int restore(@Param("id") Long id,
                @Param("endTime") LocalTime endTime,
                @Param("capacity") Integer capacity,
                @Param("updateBy") Long updateBy);

    @Insert("insert into t_expert_schedule (id, expert_id, schedule_date, start_time, end_time, capacity, booked, " +
            "status, create_by, create_time, update_time, deleted) " +
            "values (#{id}, #{expertId}, #{scheduleDate}, #{startTime}, #{endTime}, #{capacity}, 0, 1, " +
            "#{createBy}, now(), now(), 0)")
    int insert(ExpertSchedule schedule);

    @Update("update t_expert_schedule set deleted = 1, update_time = now() where id = #{id} and deleted = 0")
    int softDelete(@Param("id") Long id);

    /**
     * 确认预约时占用容量；返回 0 表示已约满。
     */
    @Update("update t_expert_schedule set booked = booked + 1, update_time = now() " +
            "where id = #{id} and deleted = 0 and booked < capacity")
    int incrementBooked(@Param("id") Long id);

    @Update("update t_expert_schedule set booked = booked - 1, update_time = now() " +
            "where id = #{id} and deleted = 0 and booked > 0")
    int decrementBooked(@Param("id") Long id);
}
