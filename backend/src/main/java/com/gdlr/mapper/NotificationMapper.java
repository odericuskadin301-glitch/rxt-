package com.gdlr.mapper;

import com.gdlr.model.entity.Notification;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 通知表 t_notification
 */
@Mapper
public interface NotificationMapper {

    /**
     * 当前用户的通知分页，可按类型与已读状态筛选。分页由 Service 层 PageHelper 控制。
     */
    @Select("<script>" +
            "select * from t_notification where user_id = #{userId} and deleted = 0 " +
            "<if test='notifyType != null and notifyType != \"\"'> and notify_type = #{notifyType} </if>" +
            "<if test='isRead != null'> and is_read = #{isRead} </if>" +
            "order by is_read asc, create_time desc, id desc" +
            "</script>")
    List<Notification> page(@Param("userId") Long userId,
                            @Param("notifyType") String notifyType,
                            @Param("isRead") Integer isRead);

    @Select("select * from t_notification where id = #{id} and deleted = 0")
    Notification findById(@Param("id") Long id);

    /**
     * 标记单条通知已读；已读的不会重复更新，保证接口幂等。
     */
    @Update("update t_notification set is_read = 1, read_at = now(), update_time = now() " +
            "where id = #{id} and user_id = #{userId} and is_read = 0 and deleted = 0")
    int markRead(@Param("id") Long id, @Param("userId") Long userId);

    /**
     * 当前用户全部未读通知标记已读，返回本次更新条数。
     */
    @Update("update t_notification set is_read = 1, read_at = now(), update_time = now() " +
            "where user_id = #{userId} and is_read = 0 and deleted = 0")
    int markAllRead(@Param("userId") Long userId);

    @Select("select count(*) from t_notification where user_id = #{userId} and is_read = 0 and deleted = 0")
    int countUnread(@Param("userId") Long userId);

    @Insert("insert into t_notification (id, user_id, notify_type, title, content, biz_id, is_read, " +
            "create_by, create_time) values (#{id}, #{userId}, #{notifyType}, #{title}, #{content}, " +
            "#{bizId}, 0, #{createBy}, now())")
    int insert(Notification notification);
}
