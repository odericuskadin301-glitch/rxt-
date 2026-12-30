package com.gdlr.mapper;

import com.gdlr.model.QUERY.DemandQuery;
import com.gdlr.model.VO.DemandVO;
import com.gdlr.model.entity.Demand;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 求购需求表 t_demand
 */
@Mapper
public interface DemandMapper {

    String VO_COLUMNS = "d.id as id, d.title as title, d.category_id as categoryId, c.name as categoryName, " +
            "d.quantity as quantity, d.unit as unit, d.expect_price as expectPrice, " +
            "date_format(d.delivery_date, '%Y-%m-%d') as deliveryDate, " +
            "d.province as province, d.city as city, d.description as description, " +
            "d.contact_name as contactName, d.contact_phone as contactPhone, " +
            "d.demand_status as demandStatus, d.audit_status as auditStatus, d.audit_remark as auditRemark, " +
            "d.publisher_id as publisherId, u.nickname as publisherName, " +
            "date_format(d.create_time, '%Y-%m-%d %H:%i:%s') as createdAt " +
            "from t_demand d " +
            "left join t_category c on c.id = d.category_id and c.deleted = 0 " +
            "left join t_user u on u.id = d.publisher_id and u.deleted = 0 ";

    /**
     * 需求分页/条件查询。分页由 Service 层 PageHelper 控制，SQL 中不写 limit。
     * <p>M03-01、M03-02、M03-05、M03-06、M03-11 共用。
     */
    @Select("<script>" +
            "select " + VO_COLUMNS +
            "where d.deleted = 0 " +
            "<if test='publicOnly != null and publicOnly'> and d.demand_status = 20 and d.audit_status = 1 </if>" +
            "<if test='publisherId != null and publisherId != \"\"'> and d.publisher_id = #{publisherId} </if>" +
            "<if test='categoryId != null and categoryId != \"\"'> and d.category_id = #{categoryId} </if>" +
            "<if test='demandStatus != null'> and d.demand_status = #{demandStatus} </if>" +
            "<if test='auditStatus != null'> and d.audit_status = #{auditStatus} </if>" +
            "<if test='province != null and province != \"\"'> and d.province = #{province} </if>" +
            "<if test='city != null and city != \"\"'> and d.city = #{city} </if>" +
            "<if test='keyword != null and keyword != \"\"'> and (d.title like concat('%', #{keyword}, '%') " +
            "or d.description like concat('%', #{keyword}, '%') " +
            "or c.name like concat('%', #{keyword}, '%')) </if>" +
            "<if test='startTime != null and startTime != \"\"'> and d.create_time &gt;= #{startTime} </if>" +
            "<if test='endTime != null and endTime != \"\"'> and d.create_time &lt;= #{endTime} </if>" +
            "<choose>" +
            "<when test=\"sort == 'quantityDesc'\">order by d.quantity desc, d.create_time desc</when>" +
            "<when test=\"sort == 'deadlineAsc'\">order by d.delivery_date asc, d.create_time desc</when>" +
            "<otherwise>order by d.create_time desc</otherwise>" +
            "</choose>" +
            "</script>")
    List<DemandVO> search(DemandQuery query);

    @Select("select " + VO_COLUMNS + "where d.id = #{id} and d.deleted = 0")
    DemandVO findVoById(@Param("id") Long id);

    /**
     * 最新/推荐需求：进行中且审核通过，按发布时间倒序。
     */
    @Select("select " + VO_COLUMNS +
            "where d.deleted = 0 and d.demand_status = 20 and d.audit_status = 1 " +
            "order by d.create_time desc limit #{limit}")
    List<DemandVO> recommend(@Param("limit") int limit);

    @Select("select * from t_demand where id = #{id} and deleted = 0")
    Demand findById(@Param("id") Long id);

    @Insert("insert into t_demand (id, title, category_id, quantity, unit, expect_price, delivery_date, " +
            "province, city, description, contact_name, contact_phone, demand_status, audit_status, " +
            "audit_remark, audit_by, audit_time, publisher_id, create_by, create_time, update_by, update_time, deleted) " +
            "values (#{id}, #{title}, #{categoryId}, #{quantity}, #{unit}, #{expectPrice}, #{deliveryDate}, " +
            "#{province}, #{city}, #{description}, #{contactName}, #{contactPhone}, #{demandStatus}, #{auditStatus}, " +
            "#{auditRemark}, #{auditBy}, #{auditTime}, #{publisherId}, #{createBy}, now(), #{updateBy}, now(), 0)")
    int insert(Demand demand);

    @Update("update t_demand set title = #{title}, category_id = #{categoryId}, quantity = #{quantity}, " +
            "unit = #{unit}, expect_price = #{expectPrice}, delivery_date = #{deliveryDate}, province = #{province}, " +
            "city = #{city}, description = #{description}, contact_name = #{contactName}, contact_phone = #{contactPhone}, " +
            "demand_status = #{demandStatus}, audit_status = #{auditStatus}, audit_remark = #{auditRemark}, " +
            "audit_by = #{auditBy}, audit_time = #{auditTime}, update_by = #{updateBy}, update_time = now() " +
            "where id = #{id} and deleted = 0")
    int update(Demand demand);

    @Update("update t_demand set demand_status = #{demandStatus}, update_by = #{updateBy}, update_time = now() " +
            "where id = #{id} and deleted = 0")
    int updateStatus(@Param("id") Long id, @Param("demandStatus") Integer demandStatus, @Param("updateBy") Long updateBy);

    @Update("update t_demand set audit_status = #{auditStatus}, demand_status = #{demandStatus}, " +
            "audit_remark = #{auditRemark}, audit_by = #{auditBy}, audit_time = now(), update_time = now() " +
            "where id = #{id} and deleted = 0")
    int updateAudit(@Param("id") Long id,
                    @Param("auditStatus") Integer auditStatus,
                    @Param("demandStatus") Integer demandStatus,
                    @Param("auditRemark") String auditRemark,
                    @Param("auditBy") Long auditBy);

    @Update("update t_demand set deleted = 1, update_time = now() where id = #{id} and deleted = 0")
    int logicDelete(@Param("id") Long id);
}
