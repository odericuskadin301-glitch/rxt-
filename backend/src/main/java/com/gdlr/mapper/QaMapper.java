package com.gdlr.mapper;

import com.gdlr.model.QUERY.QaQuery;
import com.gdlr.model.VO.AnswerVO;
import com.gdlr.model.VO.QaVO;
import com.gdlr.model.entity.Qa;
import com.gdlr.model.entity.QaAnswer;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 专家问答表 t_qa 与回复表 t_qa_answer
 */
@Mapper
public interface QaMapper {

    String VO_COLUMNS = "q.id as id, q.title as title, q.content as content, q.field_code as fieldCode, " +
            "d.dict_name as fieldName, q.asker_id as askerId, u.nickname as askerName, u.avatar_url as askerAvatar, " +
            "nullif(q.expert_id, 0) as expertId, q.qa_status as qaStatus, q.answer_count as answerCount, " +
            "date_format(q.create_time, '%Y-%m-%d %H:%i:%s') as createdAt, " +
            "date_format(q.update_time, '%Y-%m-%d %H:%i:%s') as updatedAt " +
            "from t_qa q " +
            "left join t_dict d on d.dict_type = 'EXPERT_FIELD' and d.dict_code = q.field_code and d.deleted = 0 " +
            "left join t_user u on u.id = q.asker_id and u.deleted = 0 ";

    /**
     * 问答分页/条件查询。分页由 Service 层 PageHelper 控制，SQL 中不写 limit。
     * <p>images 与 answers 由 Service 回填。
     */
    @Select("<script>" +
            "select " + VO_COLUMNS +
            "where q.deleted = 0 " +
            "<if test='excludeClosed != null and excludeClosed'> and q.qa_status != 30 </if>" +
            "<if test='fieldCode != null and fieldCode != \"\"'> and q.field_code = #{fieldCode} </if>" +
            "<if test='qaStatus != null'> and q.qa_status = #{qaStatus} </if>" +
            "<if test='expertId != null and expertId != \"\"'> and q.expert_id = #{expertId} </if>" +
            "<if test='askerId != null and askerId != \"\"'> and q.asker_id = #{askerId} </if>" +
            "<if test='keyword != null and keyword != \"\"'> and (q.title like concat('%', #{keyword}, '%') " +
            "or q.content like concat('%', #{keyword}, '%')) </if>" +
            "<if test='startTime != null and startTime != \"\"'> and q.create_time &gt;= #{startTime} </if>" +
            "<if test='endTime != null and endTime != \"\"'> and q.create_time &lt;= #{endTime} </if>" +
            "<choose>" +
            "<when test=\"sort == 'hot'\">order by q.answer_count desc, q.create_time desc</when>" +
            "<otherwise>order by q.create_time desc</otherwise>" +
            "</choose>" +
            "</script>")
    List<QaVO> search(QaQuery query);

    @Select("select " + VO_COLUMNS + "where q.id = #{id} and q.deleted = 0")
    QaVO findVoById(@Param("id") Long id);

    @Select("select * from t_qa where id = #{id} and deleted = 0")
    Qa findById(@Param("id") Long id);

    @Select("select count(*) from t_qa where id = #{id} and deleted = 0")
    int countById(@Param("id") Long id);

    /**
     * 专家待回复：指定给本人且未回复 + 本人领域内的公共问题。
     */
    @Select("<script>" +
            "select " + VO_COLUMNS +
            "where q.deleted = 0 and q.qa_status = 10 and ( q.expert_id = #{expertId} " +
            "<if test='myFieldCode != null and myFieldCode != \"\"'> or (q.expert_id = 0 and q.field_code = #{myFieldCode}) </if>" +
            ") " +
            "<if test='fieldCode != null and fieldCode != \"\"'> and q.field_code = #{fieldCode} </if>" +
            "order by q.create_time desc" +
            "</script>")
    List<QaVO> expertPendingPage(@Param("expertId") Long expertId,
                                 @Param("myFieldCode") String myFieldCode,
                                 @Param("fieldCode") String fieldCode);

    /**
     * 专家已回复的问答。
     */
    @Select("select " + VO_COLUMNS +
            "where q.deleted = 0 and exists (select 1 from t_qa_answer a " +
            "where a.qa_id = q.id and a.expert_id = #{expertId} and a.deleted = 0) " +
            "order by q.create_time desc")
    List<QaVO> expertAnsweredPage(@Param("expertId") Long expertId);

    @Insert("insert into t_qa (id, title, content, images, field_code, asker_id, expert_id, qa_status, " +
            "answer_count, create_by, create_time, update_by, update_time, deleted) " +
            "values (#{id}, #{title}, #{content}, #{images}, #{fieldCode}, #{askerId}, #{expertId}, #{qaStatus}, " +
            "0, #{createBy}, now(), #{updateBy}, now(), 0)")
    int insert(Qa qa);

    @Update("update t_qa set title = #{title}, content = #{content}, images = #{images}, " +
            "field_code = #{fieldCode}, expert_id = #{expertId}, update_by = #{updateBy}, update_time = now() " +
            "where id = #{id} and deleted = 0")
    int update(Qa qa);

    @Update("update t_qa set qa_status = #{qaStatus}, update_time = now() where id = #{id} and deleted = 0")
    int updateStatus(@Param("id") Long id, @Param("qaStatus") Integer qaStatus);

    @Update("update t_qa set qa_status = 30, closed_at = now(), update_time = now() " +
            "where id = #{id} and deleted = 0 and qa_status in (10, 20)")
    int close(@Param("id") Long id);

    @Update("update t_qa set deleted = 1, update_time = now() where id = #{id} and deleted = 0")
    int logicDelete(@Param("id") Long id);

    @Update("update t_qa set answer_count = answer_count + 1, update_time = now() " +
            "where id = #{id} and deleted = 0")
    int incrementAnswerCount(@Param("id") Long id);

    /**
     * 回复前占位：仅在问答未被关闭时累加回复数，返回 0 表示已关闭或不存在。
     */
    @Update("update t_qa set answer_count = answer_count + 1, update_time = now() " +
            "where id = #{id} and deleted = 0 and qa_status in (10, 20)")
    int incrementAnswerCountIfOpen(@Param("id") Long id);

    @Update("update t_qa set qa_status = 20, update_time = now() " +
            "where id = #{id} and deleted = 0 and qa_status = 10")
    int markReplied(@Param("id") Long id);

    /**
     * 批量查询问题图片 JSON，供列表回填 images。
     */
    @Select("<script>" +
            "select id, images from t_qa where id in " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>#{id}</foreach>" +
            "</script>")
    List<Qa> listImagesByIds(@Param("ids") List<Long> ids);

    /* ---------------- 专家回复 ---------------- */

    @Insert("insert into t_qa_answer (id, qa_id, expert_id, content, create_by, create_time, update_time, deleted) " +
            "values (#{id}, #{qaId}, #{expertId}, #{content}, #{createBy}, now(), now(), 0)")
    int insertAnswer(QaAnswer answer);

    @Select("select a.id as id, a.qa_id as qaId, a.expert_id as expertId, e.name as expertName, " +
            "e.avatar_url as expertAvatar, a.content as content, " +
            "date_format(a.create_time, '%Y-%m-%d %H:%i:%s') as createdAt " +
            "from t_qa_answer a left join t_expert e on e.id = a.expert_id and e.deleted = 0 " +
            "where a.qa_id = #{qaId} and a.deleted = 0 order by a.create_time asc, a.id asc")
    List<AnswerVO> listAnswersByQaId(@Param("qaId") Long qaId);

    @Select("select a.id as id, a.qa_id as qaId, a.expert_id as expertId, e.name as expertName, " +
            "e.avatar_url as expertAvatar, a.content as content, " +
            "date_format(a.create_time, '%Y-%m-%d %H:%i:%s') as createdAt " +
            "from t_qa_answer a left join t_expert e on e.id = a.expert_id and e.deleted = 0 " +
            "where a.id = #{id} and a.deleted = 0")
    AnswerVO findAnswerById(@Param("id") Long id);

    @Update("update t_qa_answer set deleted = 1, update_time = now() where qa_id = #{qaId} and deleted = 0")
    int logicDeleteAnswersByQaId(@Param("qaId") Long qaId);
}
