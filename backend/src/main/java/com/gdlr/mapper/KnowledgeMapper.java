package com.gdlr.mapper;

import com.gdlr.model.QUERY.KnowledgeQuery;
import com.gdlr.model.VO.KnowledgeVO;
import com.gdlr.model.entity.Knowledge;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

/**
 * 农业知识表 t_knowledge
 */
@Mapper
public interface KnowledgeMapper {

    String VO_COLUMNS = "k.id as id, k.title as title, k.summary as summary, k.cover_url as coverUrl, " +
            "k.category_id as categoryId, c.name as categoryName, " +
            "k.author_id as authorId, e.name as authorName, e.avatar_url as authorAvatar, " +
            "k.view_count as viewCount, k.knowledge_status as knowledgeStatus, k.audit_status as auditStatus, " +
            "k.audit_remark as auditRemark, " +
            "date_format(k.published_at, '%Y-%m-%d %H:%i:%s') as publishedAt, " +
            "date_format(k.create_time, '%Y-%m-%d %H:%i:%s') as createdAt " +
            "from t_knowledge k " +
            "left join t_category c on c.id = k.category_id and c.deleted = 0 " +
            "left join t_expert e on e.id = k.author_id and e.deleted = 0 ";

    /**
     * 知识分页/条件查询。分页由 Service 层 PageHelper 控制，SQL 中不写 limit。
     * <p>M04-01、M04-02、M04-05、M04-10 共用。列表不返回正文 content。
     */
    @Select("<script>" +
            "select " + VO_COLUMNS +
            "where k.deleted = 0 " +
            "<if test='publicOnly != null and publicOnly'> and k.knowledge_status = 30 and k.audit_status = 1 </if>" +
            "<if test='authorId != null and authorId != \"\"'> and k.author_id = #{authorId} </if>" +
            "<if test='categoryId != null and categoryId != \"\"'> and k.category_id = #{categoryId} </if>" +
            "<if test='knowledgeStatus != null'> and k.knowledge_status = #{knowledgeStatus} </if>" +
            "<if test='auditStatus != null'> and k.audit_status = #{auditStatus} </if>" +
            "<if test='keyword != null and keyword != \"\"'> and (k.title like concat('%', #{keyword}, '%') " +
            "or k.summary like concat('%', #{keyword}, '%') " +
            "or k.content like concat('%', #{keyword}, '%')) </if>" +
            "<if test='startTime != null and startTime != \"\"'> and k.create_time &gt;= #{startTime} </if>" +
            "<if test='endTime != null and endTime != \"\"'> and k.create_time &lt;= #{endTime} </if>" +
            "<choose>" +
            "<when test=\"sort == 'hot'\">order by k.view_count desc, k.create_time desc</when>" +
            "<otherwise>order by k.create_time desc</otherwise>" +
            "</choose>" +
            "</script>")
    List<KnowledgeVO> search(KnowledgeQuery query);

    @Select("select " + VO_COLUMNS + "where k.id = #{id} and k.deleted = 0")
    KnowledgeVO findVoById(@Param("id") Long id);

    /**
     * 推荐知识：已发布，按阅读量与发布时间综合排序。
     */
    @Select("select " + VO_COLUMNS +
            "where k.deleted = 0 and k.knowledge_status = 30 and k.audit_status = 1 " +
            "order by k.view_count desc, k.create_time desc limit #{limit}")
    List<KnowledgeVO> recommend(@Param("limit") int limit);

    @Select("select * from t_knowledge where id = #{id} and deleted = 0")
    Knowledge findById(@Param("id") Long id);

    @Insert("insert into t_knowledge (id, title, summary, content, cover_url, category_id, author_id, " +
            "view_count, knowledge_status, audit_status, audit_remark, audit_by, audit_time, published_at, " +
            "create_by, create_time, update_by, update_time, deleted) " +
            "values (#{id}, #{title}, #{summary}, #{content}, #{coverUrl}, #{categoryId}, #{authorId}, " +
            "0, #{knowledgeStatus}, #{auditStatus}, #{auditRemark}, #{auditBy}, #{auditTime}, #{publishedAt}, " +
            "#{createBy}, now(), #{updateBy}, now(), 0)")
    int insert(Knowledge knowledge);

    @Update("update t_knowledge set title = #{title}, summary = #{summary}, content = #{content}, " +
            "cover_url = #{coverUrl}, category_id = #{categoryId}, knowledge_status = #{knowledgeStatus}, " +
            "audit_status = #{auditStatus}, audit_remark = #{auditRemark}, audit_by = #{auditBy}, " +
            "audit_time = #{auditTime}, published_at = #{publishedAt}, update_by = #{updateBy}, update_time = now() " +
            "where id = #{id} and deleted = 0")
    int update(Knowledge knowledge);

    @Update("update t_knowledge set knowledge_status = #{knowledgeStatus}, update_by = #{updateBy}, " +
            "update_time = now() where id = #{id} and deleted = 0")
    int updateStatus(@Param("id") Long id,
                     @Param("knowledgeStatus") Integer knowledgeStatus,
                     @Param("updateBy") Long updateBy);

    /**
     * 审核：通过时写入发布时间。
     */
    @Update("update t_knowledge set audit_status = #{auditStatus}, knowledge_status = #{knowledgeStatus}, " +
            "audit_remark = #{auditRemark}, audit_by = #{auditBy}, audit_time = now(), " +
            "published_at = case when #{knowledgeStatus} = 30 then now() else published_at end, " +
            "update_time = now() where id = #{id} and deleted = 0")
    int updateAudit(@Param("id") Long id,
                    @Param("auditStatus") Integer auditStatus,
                    @Param("knowledgeStatus") Integer knowledgeStatus,
                    @Param("auditRemark") String auditRemark,
                    @Param("auditBy") Long auditBy);

    @Update("update t_knowledge set view_count = view_count + 1 where id = #{id} and deleted = 0")
    int increaseViewCount(@Param("id") Long id);

    @Update("update t_knowledge set deleted = 1, update_time = now() where id = #{id} and deleted = 0")
    int logicDelete(@Param("id") Long id);

    /**
     * 按知识分类统计已发布数量，用于分类树。
     */
    @Select("select category_id as categoryId, count(*) as cnt from t_knowledge " +
            "where deleted = 0 and knowledge_status = 30 group by category_id")
    List<Map<String, Object>> countPublishedGroupByCategory();
}
