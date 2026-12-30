package com.gdlr.mapper;

import com.gdlr.model.VO.BankVO;
import com.gdlr.model.entity.Bank;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 银行表 t_bank
 */
@Mapper
public interface BankMapper {

    String VO_COLUMNS = "b.id as id, b.name as name, b.logo_url as logoUrl, b.credit_code as creditCode, " +
            "b.contact_name as contactName, b.contact_phone as contactPhone, b.address as address, " +
            "b.introduction as introduction, b.status as status, " +
            "(select count(*) from t_finance_product p where p.bank_id = b.id and p.deleted = 0 and p.status = 1) " +
            "as productCount " +
            "from t_bank b ";

    @Select("<script>" +
            "select " + VO_COLUMNS +
            "where b.deleted = 0 and b.status = 1 " +
            "<if test='keyword != null and keyword != \"\"'> and b.name like concat('%', #{keyword}, '%') </if>" +
            "order by b.id asc" +
            "</script>")
    List<BankVO> list(@Param("keyword") String keyword);

    @Select("select " + VO_COLUMNS + "where b.id = #{id} and b.deleted = 0")
    BankVO findVoById(@Param("id") Long id);

    @Select("select * from t_bank where id = #{id} and deleted = 0")
    Bank findById(@Param("id") Long id);

    /**
     * M11-08 维护本行对外展示信息，只更新传入的字段。
     * 机构名称与统一社会信用代码不在可修改范围内。
     */
    @Update("<script>update t_bank <set>" +
            "<if test='logoUrl != null'>logo_url = #{logoUrl},</if>" +
            "<if test='contactName != null'>contact_name = #{contactName},</if>" +
            "<if test='contactPhone != null'>contact_phone = #{contactPhone},</if>" +
            "<if test='address != null'>address = #{address},</if>" +
            "<if test='introduction != null'>introduction = #{introduction},</if>" +
            "update_by = #{updateBy}, update_time = now()" +
            "</set> where id = #{id} and deleted = 0" +
            "</script>")
    int updateProfile(Bank bank);

    /* ---------------- 后台管理 M12 ---------------- */

    /**
     * M12-16 后台银行分页查询。分页由 Service 层 PageHelper 控制。
     */
    @Select("<script>" +
            "select " + VO_COLUMNS +
            "where b.deleted = 0 " +
            "<if test='keyword != null and keyword != \"\"'> and b.name like concat('%', #{keyword}, '%') </if>" +
            "<if test='status != null'> and b.status = #{status} </if>" +
            "order by b.create_time desc, b.id desc" +
            "</script>")
    List<BankVO> page(@Param("keyword") String keyword, @Param("status") Integer status);

    @Select("select count(*) from t_bank where name = #{name} and deleted = 0")
    int countByName(@Param("name") String name);

    @Select("select count(*) from t_bank where credit_code = #{creditCode} and deleted = 0")
    int countByCreditCode(@Param("creditCode") String creditCode);

    /**
     * 进行中的融资申请（待审核 20、补充材料 30、审核通过待放款 40），用于判断银行能否删除。
     */
    @Select("select count(*) from t_finance_apply where deleted = 0 and bank_id = #{bankId} " +
            "and finance_status in (20, 30, 40)")
    int countActiveFinances(@Param("bankId") Long bankId);

    @Insert("insert into t_bank (id, name, logo_url, credit_code, contact_name, contact_phone, address, " +
            "introduction, status, create_by, create_time, update_by, update_time, deleted) " +
            "values (#{id}, #{name}, #{logoUrl}, #{creditCode}, #{contactName}, #{contactPhone}, #{address}, " +
            "#{introduction}, #{status}, #{createBy}, now(), #{updateBy}, now(), 0)")
    int insert(Bank bank);

    /**
     * M12-18 后台修改银行资料，只更新传入的字段。
     */
    @Update("<script>update t_bank <set>" +
            "<if test='name != null'>name = #{name},</if>" +
            "<if test='contactName != null'>contact_name = #{contactName},</if>" +
            "<if test='contactPhone != null'>contact_phone = #{contactPhone},</if>" +
            "<if test='status != null'>status = #{status},</if>" +
            "update_by = #{updateBy}, update_time = now()" +
            "</set> where id = #{id} and deleted = 0</script>")
    int updateByAdmin(Bank bank);

    @Update("update t_bank set status = 0, deleted = 1, update_by = #{updateBy}, update_time = now() " +
            "where id = #{id} and deleted = 0")
    int logicDelete(@Param("id") Long id, @Param("updateBy") Long updateBy);
}
