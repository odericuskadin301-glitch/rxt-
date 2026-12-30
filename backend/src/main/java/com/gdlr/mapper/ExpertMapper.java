package com.gdlr.mapper;

import com.gdlr.model.QUERY.ExpertQuery;
import com.gdlr.model.VO.ExpertVO;
import com.gdlr.model.entity.Expert;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 专家表 t_expert
 */
@Mapper
public interface ExpertMapper {

    String VO_COLUMNS = "e.id as id, e.user_id as userId, e.name as name, e.avatar_url as avatarUrl, " +
            "e.field_code as fieldCode, d.dict_name as fieldName, e.title as title, " +
            "e.organization as organization, e.province as province, e.city as city, " +
            "e.introduction as introduction, e.rating as rating, e.answered_count as answeredCount, " +
            "e.appointment_count as appointmentCount, e.status as status, " +
            "date_format(e.create_time, '%Y-%m-%d %H:%i:%s') as createdAt " +
            "from t_expert e " +
            "left join t_dict d on d.dict_type = 'EXPERT_FIELD' and d.dict_code = e.field_code and d.deleted = 0 ";

    /**
     * 专家分页/条件查询。分页由 Service 层 PageHelper 控制，SQL 中不写 limit。
     * <p>serviceModes 由 Service 批量回填。
     */
    @Select("<script>" +
            "select " + VO_COLUMNS +
            "where e.deleted = 0 " +
            "<if test='status != null'> and e.status = #{status} </if>" +
            "<if test='fieldCode != null and fieldCode != \"\"'> and e.field_code = #{fieldCode} </if>" +
            "<if test='province != null and province != \"\"'> and e.province = #{province} </if>" +
            "<if test='city != null and city != \"\"'> and e.city = #{city} </if>" +
            "<if test='keyword != null and keyword != \"\"'> and (e.name like concat('%', #{keyword}, '%') " +
            "or e.organization like concat('%', #{keyword}, '%') " +
            "or e.introduction like concat('%', #{keyword}, '%')) </if>" +
            "<choose>" +
            "<when test=\"sort == 'answeredDesc'\">order by e.answered_count desc, e.id asc</when>" +
            "<when test=\"sort == 'ratingDesc'\">order by e.rating desc, e.id asc</when>" +
            "<otherwise>order by e.create_time desc</otherwise>" +
            "</choose>" +
            "</script>")
    List<ExpertVO> search(ExpertQuery query);

    @Select("select " + VO_COLUMNS + "where e.id = #{id} and e.deleted = 0")
    ExpertVO findVoById(@Param("id") Long id);

    @Select("select * from t_expert where id = #{id} and deleted = 0")
    Expert findById(@Param("id") Long id);

    @Select("select count(*) from t_expert where id = #{id} and deleted = 0")
    int countById(@Param("id") Long id);

    /**
     * 批量查询服务方式原文（逗号分隔），供列表回填 serviceModes。
     */
    @Select("<script>" +
            "select id, service_modes from t_expert where deleted = 0 and id in " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>#{id}</foreach>" +
            "</script>")
    List<Expert> listServiceModesByIds(@Param("ids") List<Long> ids);

    @Update("update t_expert set name = #{name}, field_code = #{fieldCode}, title = #{title}, " +
            "organization = #{organization}, province = #{province}, city = #{city}, " +
            "introduction = #{introduction}, service_modes = #{serviceModes}, avatar_url = #{avatarUrl}, " +
            "update_by = #{updateBy}, update_time = now() where id = #{id} and deleted = 0")
    int updateProfile(Expert expert);

    @Update("update t_expert set answered_count = answered_count + 1, update_time = now() " +
            "where id = #{id} and deleted = 0")
    int incrementAnsweredCount(@Param("id") Long id);

    /* ---------------- 后台管理 M12 ---------------- */

    @Select("select * from t_expert where user_id = #{userId} and deleted = 0 limit 1")
    Expert findByUserId(@Param("userId") Long userId);

    @Insert("insert into t_expert (id, user_id, name, avatar_url, field_code, title, organization, province, " +
            "city, introduction, service_modes, rating, answered_count, appointment_count, status, create_by, " +
            "create_time, update_by, update_time, deleted) " +
            "values (#{id}, #{userId}, #{name}, #{avatarUrl}, #{fieldCode}, #{title}, #{organization}, " +
            "#{province}, #{city}, #{introduction}, #{serviceModes}, #{rating}, #{answeredCount}, " +
            "#{appointmentCount}, #{status}, #{createBy}, now(), #{updateBy}, now(), 0)")
    int insert(Expert expert);

    /**
     * M12-10 后台修改专家档案，只更新传入的字段。
     */
    @Update("<script>update t_expert <set>" +
            "<if test='status != null'>status = #{status},</if>" +
            "<if test='name != null'>name = #{name},</if>" +
            "<if test='fieldCode != null'>field_code = #{fieldCode},</if>" +
            "<if test='title != null'>title = #{title},</if>" +
            "<if test='organization != null'>organization = #{organization},</if>" +
            "update_by = #{updateBy}, update_time = now()" +
            "</set> where id = #{id} and deleted = 0</script>")
    int updateByAdmin(Expert expert);

    @Update("update t_expert set status = 0, deleted = 1, update_by = #{updateBy}, update_time = now() " +
            "where id = #{id} and deleted = 0")
    int logicDelete(@Param("id") Long id, @Param("updateBy") Long updateBy);
}
