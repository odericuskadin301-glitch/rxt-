package com.gdlr.mapper;

import com.gdlr.model.QUERY.UserQuery;
import com.gdlr.model.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserMapper {

    User findByUsernameOrPhone(String usernameOrPhone);

    @Update("update t_user set last_login_at = now(), last_login_ip = #{ip}, " +
            "login_fail_count = 0, locked_until = null where id = #{id}")
    Integer updateLoginInfo(@Param("id") Long id,@Param("ip") String ip);

    @Select("select * from t_user where id = #{userId} and deleted = 0")
    User findById(Long userId);

    @Insert("insert into t_user (id, username, password, nickname, phone, role, user_type, status, " +
            "expert_id, bank_id, create_by, update_by) " +
            "values (#{id}, #{username}, #{password}, #{nickname}, #{phone}, #{role}, #{userType}, #{status}, " +
            "#{expertId}, #{bankId}, #{createBy}, #{updateBy})")
    int insert(User user);

    @Select("select count(*) from t_user where username = #{username}")
    int countByUsername(@Param("username") String username);

    @Select("select count(*) from t_user where phone = #{phone}")
    int countByPhone(@Param("phone") String phone);

    @Select("select * from t_user where phone = #{phone} and deleted = 0 limit 1")
    User findByPhone(@Param("phone") String phone);

    @Update("update t_user set " +
            "locked_until = case when login_fail_count + 1 >= 5 " +
            "                    then date_add(now(), interval 3 minute) else locked_until end, " +
            "login_fail_count = case when login_fail_count + 1 >= 5 " +
            "                    then 0 else login_fail_count + 1 end " +
            "where id = #{id}")
    int increaseLoginFail(@Param("id") Long id);

    @Update("update t_user set nickname = #{nickname}, real_name = #{realName}, gender = #{gender}, " +
            "email = #{email}, phone = #{phone}, user_type = #{userType}, update_time = now() " +
            "where id = #{id}")
    int updateProfile(User user);

    @Update("update t_user set password = #{password}, update_time = now() where id = #{id}")
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    @Update("update t_user set avatar_url = #{avatarUrl}, update_time = now() where id = #{id}")
    int updateAvatar(@Param("id") Long id, @Param("avatarUrl") String avatarUrl);

    /* ---------------- 后台管理 M12 ---------------- */

    /**
     * M12-02 后台用户分页查询。分页由 Service 层 PageHelper 控制。
     */
    @Select("<script>" +
            "select * from t_user where deleted = 0 " +
            "<if test='keyword != null and keyword != \"\"'> and (username like concat('%', #{keyword}, '%') " +
            "or nickname like concat('%', #{keyword}, '%') or phone like concat('%', #{keyword}, '%')) </if>" +
            "<if test='role != null and role != \"\"'> and role = #{role} </if>" +
            "<if test='userType != null and userType != \"\"'> and user_type = #{userType} </if>" +
            "<if test='status != null'> and status = #{status} </if>" +
            "<if test='startTime != null and startTime != \"\"'> and create_time &gt;= #{startTime} </if>" +
            "<if test='endTime != null and endTime != \"\"'> and create_time &lt;= #{endTime} </if>" +
            "order by create_time desc, id desc" +
            "</script>")
    List<User> search(UserQuery query);

    /**
     * M12-04 后台修改用户，只更新传入的字段。
     */
    @Update("<script>update t_user <set>" +
            "<if test='nickname != null'>nickname = #{nickname},</if>" +
            "<if test='realName != null'>real_name = #{realName},</if>" +
            "<if test='phone != null'>phone = #{phone},</if>" +
            "<if test='email != null'>email = #{email},</if>" +
            "<if test='role != null'>role = #{role},</if>" +
            "<if test='userType != null'>user_type = #{userType},</if>" +
            "update_by = #{updateBy}, update_time = now()" +
            "</set> where id = #{id} and deleted = 0</script>")
    int updateByAdmin(User user);

    @Update("update t_user set status = #{status}, remark = #{remark}, update_by = #{updateBy}, " +
            "update_time = now() where id = #{id} and deleted = 0")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status,
                     @Param("remark") String remark, @Param("updateBy") Long updateBy);

    @Update("update t_user set deleted = 1, status = 0, update_by = #{updateBy}, update_time = now() " +
            "where id = #{id} and deleted = 0")
    int logicDelete(@Param("id") Long id, @Param("updateBy") Long updateBy);

    @Update("update t_user set expert_id = #{expertId}, update_by = #{updateBy}, update_time = now() " +
            "where id = #{id} and deleted = 0")
    int updateExpertId(@Param("id") Long id, @Param("expertId") Long expertId, @Param("updateBy") Long updateBy);

    @Select("select count(*) from t_user where phone = #{phone} and id <> #{id} and deleted = 0")
    int countByPhoneExcluding(@Param("phone") String phone, @Param("id") Long id);

    /**
     * 存在未完成订单（待支付 10、待发货 20、待收货 30）。
     */
    @Select("select count(*) from t_order where deleted = 0 and order_status in (10, 20, 30) " +
            "and (buyer_id = #{userId} or seller_id = #{userId})")
    int countUnfinishedOrders(@Param("userId") Long userId);

    /**
     * 存在审核中的融资申请（待审核 20、补充材料 30）。
     */
    @Select("select count(*) from t_finance_apply where deleted = 0 and applicant_id = #{userId} " +
            "and finance_status in (20, 30)")
    int countPendingFinances(@Param("userId") Long userId);

    @Select("select id from t_user where bank_id = #{bankId} and deleted = 0")
    List<Long> listIdsByBankId(@Param("bankId") Long bankId);

    @Update("update t_user set status = #{status}, update_by = #{updateBy}, update_time = now() " +
            "where bank_id = #{bankId} and deleted = 0")
    int updateStatusByBankId(@Param("bankId") Long bankId, @Param("status") Integer status,
                             @Param("updateBy") Long updateBy);

    @Update("update t_user set deleted = 1, status = 0, update_by = #{updateBy}, update_time = now() " +
            "where bank_id = #{bankId} and deleted = 0")
    int logicDeleteByBankId(@Param("bankId") Long bankId, @Param("updateBy") Long updateBy);
}
