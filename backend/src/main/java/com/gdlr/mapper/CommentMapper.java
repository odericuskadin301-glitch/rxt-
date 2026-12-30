package com.gdlr.mapper;

import com.gdlr.model.QUERY.CommentQuery;
import com.gdlr.model.VO.CommentVO;
import com.gdlr.model.entity.Comment;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 评论表 t_comment
 */
@Mapper
public interface CommentMapper {

    String VO_COLUMNS = "c.id as id, c.target_type as targetType, c.target_id as targetId, " +
            "c.parent_id as parentId, c.content as content, c.user_id as userId, " +
            "u.nickname as userName, u.avatar_url as userAvatar, c.status as status, " +
            "date_format(c.create_time, '%Y-%m-%d %H:%i:%s') as createdAt " +
            "from t_comment c " +
            "left join t_user u on u.id = c.user_id and u.deleted = 0 ";

    /**
     * 评论分页查询。分页由 Service 层 PageHelper 控制，SQL 中不写 limit。
     * <p>M05-01、M05-04、M05-05 共用；images 由 Service 批量回填。
     */
    @Select("<script>" +
            "select " + VO_COLUMNS +
            "where c.deleted = 0 " +
            "<if test='targetType != null and targetType != \"\"'> and c.target_type = #{targetType} </if>" +
            "<if test='targetId != null and targetId != \"\"'> and c.target_id = #{targetId} </if>" +
            "<if test='status != null'> and c.status = #{status} </if>" +
            "<if test='userId != null and userId != \"\"'> and c.user_id = #{userId} </if>" +
            "<if test='keyword != null and keyword != \"\"'> and c.content like concat('%', #{keyword}, '%') </if>" +
            "<if test='startTime != null and startTime != \"\"'> and c.create_time &gt;= #{startTime} </if>" +
            "<if test='endTime != null and endTime != \"\"'> and c.create_time &lt;= #{endTime} </if>" +
            "<if test='topLevelOnly != null and topLevelOnly'> and c.parent_id = 0 </if>" +
            "<if test='adminView == null or adminView == false'>" +
            "<choose>" +
            "<when test='viewerUserId != null'> and (c.status = 1 or c.user_id = #{viewerUserId}) </when>" +
            "<otherwise> and c.status = 1 </otherwise>" +
            "</choose>" +
            "</if>" +
            "order by c.create_time desc" +
            "</script>")
    List<CommentVO> pageList(CommentQuery query);

    /**
     * 批量查询一级评论下的子回复（按可见性过滤），由 Service 分组后每条最多取 3 条。
     */
    @Select("<script>" +
            "select " + VO_COLUMNS +
            "where c.deleted = 0 and c.parent_id in " +
            "<foreach collection='parentIds' item='pid' open='(' separator=',' close=')'>#{pid}</foreach>" +
            "<if test='adminView == null or adminView == false'>" +
            "<choose>" +
            "<when test='viewerUserId != null'> and (c.status = 1 or c.user_id = #{viewerUserId}) </when>" +
            "<otherwise> and c.status = 1 </otherwise>" +
            "</choose>" +
            "</if>" +
            "order by c.create_time asc" +
            "</script>")
    List<CommentVO> childrenByParentIds(@Param("parentIds") List<Long> parentIds,
                                        @Param("viewerUserId") Long viewerUserId,
                                        @Param("adminView") Boolean adminView);

    @Select("select " + VO_COLUMNS + "where c.id = #{id} and c.deleted = 0")
    CommentVO findVoById(@Param("id") Long id);

    @Select("select * from t_comment where id = #{id} and deleted = 0")
    Comment findById(@Param("id") Long id);

    /**
     * 批量查询评论图片 JSON，供列表回填 images。
     */
    @Select("<script>" +
            "select id, images from t_comment where id in " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>#{id}</foreach>" +
            "</script>")
    List<Comment> listImagesByIds(@Param("ids") List<Long> ids);

    @Insert("insert into t_comment (id, target_type, target_id, parent_id, content, images, user_id, status, " +
            "create_by, create_time, update_time, deleted) " +
            "values (#{id}, #{targetType}, #{targetId}, #{parentId}, #{content}, #{images}, #{userId}, #{status}, " +
            "#{createBy}, now(), now(), 0)")
    int insert(Comment comment);

    @Update("update t_comment set deleted = 1, update_time = now() where id = #{id} and deleted = 0")
    int logicDelete(@Param("id") Long id);

    /**
     * 父评论删除后，其子回复一并隐藏。
     */
    @Update("update t_comment set status = 2, update_time = now() where parent_id = #{parentId} and deleted = 0")
    int hideChildren(@Param("parentId") Long parentId);

    @Update("update t_comment set status = #{status}, remark = #{remark}, update_by = #{updateBy}, " +
            "update_time = now() where id = #{id} and deleted = 0")
    int updateStatus(@Param("id") Long id,
                     @Param("status") Integer status,
                     @Param("remark") String remark,
                     @Param("updateBy") Long updateBy);
}
