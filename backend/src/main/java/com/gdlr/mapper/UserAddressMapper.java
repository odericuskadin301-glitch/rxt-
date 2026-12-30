package com.gdlr.mapper;

import com.gdlr.model.entity.UserAddress;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 收货地址表 t_user_address
 */
@Mapper
public interface UserAddressMapper {

    @Select("select * from t_user_address where user_id = #{userId} and deleted = 0 " +
            "order by is_default desc, create_time desc")
    List<UserAddress> findByUserId(Long userId);

    @Select("select * from t_user_address where id = #{id} and deleted = 0")
    UserAddress findById(Long id);

    @Insert("insert into t_user_address (id, user_id, receiver, phone, province, city, district, detail, is_default, create_by, create_time, update_time) " +
            "values (#{id}, #{userId}, #{receiver}, #{phone}, #{province}, #{city}, #{district}, #{detail}, #{isDefault}, #{createBy}, now(), now())")
    int insert(UserAddress address);

    @Update("update t_user_address set receiver = #{receiver}, phone = #{phone}, province = #{province}, " +
            "city = #{city}, district = #{district}, detail = #{detail}, is_default = #{isDefault}, update_time = now() " +
            "where id = #{id} and deleted = 0")
    int update(UserAddress address);

    @Update("update t_user_address set deleted = 1, update_time = now() where id = #{id} and deleted = 0")
    int deleteById(Long id);

    @Update("update t_user_address set is_default = 0 where user_id = #{userId} and deleted = 0")
    int clearDefault(Long userId);

    @Update("update t_user_address set is_default = 1, update_time = now() where id = #{id} and deleted = 0")
    int setDefault(Long id);
}
