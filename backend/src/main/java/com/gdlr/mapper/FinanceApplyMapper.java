package com.gdlr.mapper;

import com.gdlr.model.QUERY.FinanceQuery;
import com.gdlr.model.VO.FinanceVO;
import com.gdlr.model.entity.FinanceApply;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 融资申请表 t_finance_apply
 */
@Mapper
public interface FinanceApplyMapper {

    String VO_COLUMNS = "f.id as id, f.finance_no as financeNo, f.applicant_id as applicantId, " +
            "u.nickname as applicantName, u.phone as applicantPhone, f.bank_id as bankId, b.name as bankName, " +
            "f.product_id as productId, p.name as productName, f.amount as amount, f.term as term, " +
            "f.purpose as purpose, f.finance_status as financeStatus, f.audit_remark as auditRemark, " +
            "date_format(f.submitted_at, '%Y-%m-%d %H:%i:%s') as submittedAt, " +
            "date_format(f.reviewed_at, '%Y-%m-%d %H:%i:%s') as reviewedAt, " +
            "date_format(f.create_time, '%Y-%m-%d %H:%i:%s') as createdAt " +
            "from t_finance_apply f " +
            "left join t_user u on u.id = f.applicant_id and u.deleted = 0 " +
            "left join t_bank b on b.id = f.bank_id and b.deleted = 0 " +
            "left join t_finance_product p on p.id = f.product_id and p.deleted = 0 ";

    /**
     * 融资申请分页查询。分页由 Service 层 PageHelper 控制，SQL 中不写 limit。
     */
    @Select("<script>" +
            "select " + VO_COLUMNS +
            "where f.deleted = 0 " +
            "<if test='keyword != null and keyword != \"\"'> and (f.finance_no like concat('%', #{keyword}, '%') " +
            "or u.nickname like concat('%', #{keyword}, '%')) </if>" +
            "<if test='financeStatus != null'> and f.finance_status = #{financeStatus} </if>" +
            "<if test='bankId != null and bankId != \"\"'> and f.bank_id = #{bankId} </if>" +
            "<if test='applicantId != null and applicantId != \"\"'> and f.applicant_id = #{applicantId} </if>" +
            "<if test='minAmount != null'> and f.amount &gt;= #{minAmount} </if>" +
            "<if test='maxAmount != null'> and f.amount &lt;= #{maxAmount} </if>" +
            "<if test='startTime != null and startTime != \"\"'> and f.create_time &gt;= #{startTime} </if>" +
            "<if test='endTime != null and endTime != \"\"'> and f.create_time &lt;= #{endTime} </if>" +
            "<choose>" +
            "<when test=\"sort == 'amountDesc'\">order by f.amount desc, f.create_time desc</when>" +
            "<otherwise>order by f.create_time desc</otherwise>" +
            "</choose>" +
            "</script>")
    List<FinanceVO> search(FinanceQuery query);

    @Select("select " + VO_COLUMNS + "where f.id = #{id} and f.deleted = 0")
    FinanceVO findVoById(@Param("id") Long id);

    @Select("select * from t_finance_apply where id = #{id} and deleted = 0")
    FinanceApply findById(@Param("id") Long id);

    /**
     * 智能匹配候选：其他农户已提交的融资申请。
     */
    @Select("select " + VO_COLUMNS +
            "where f.deleted = 0 and f.finance_status in (20, 30, 40, 60) " +
            "and f.applicant_id <> #{excludeApplicantId} " +
            "and f.id <> #{excludeFinanceId} " +
            "order by f.create_time desc limit 200")
    List<FinanceVO> listMatchCandidates(@Param("excludeApplicantId") Long excludeApplicantId,
                                        @Param("excludeFinanceId") Long excludeFinanceId);

    /**
     * 智能匹配默认基准：最近一次申请。
     */
    @Select("select * from t_finance_apply where deleted = 0 and applicant_id = #{applicantId} " +
            "order by create_time desc limit 1")
    FinanceApply findLatestByApplicant(@Param("applicantId") Long applicantId);

    @Select("select finance_status as status, count(*) as cnt from t_finance_apply " +
            "where deleted = 0 and applicant_id = #{applicantId} group by finance_status")
    List<Map<String, Object>> countByApplicant(@Param("applicantId") Long applicantId);

    @Insert("insert into t_finance_apply (id, finance_no, applicant_id, bank_id, product_id, amount, term, purpose, " +
            "finance_status, audit_remark, approved_amount, approved_term, submitted_at, reviewed_at, create_by, " +
            "create_time, update_by, update_time, deleted) " +
            "values (#{id}, #{financeNo}, #{applicantId}, #{bankId}, #{productId}, #{amount}, #{term}, #{purpose}, " +
            "#{financeStatus}, #{auditRemark}, #{approvedAmount}, #{approvedTerm}, #{submittedAt}, #{reviewedAt}, " +
            "#{createBy}, now(), #{updateBy}, now(), 0)")
    int insert(FinanceApply apply);

    @Update("update t_finance_apply set amount = #{amount}, term = #{term}, purpose = #{purpose}, " +
            "finance_status = #{financeStatus}, audit_remark = #{auditRemark}, submitted_at = #{submittedAt}, " +
            "update_by = #{updateBy}, update_time = now() where id = #{id} and deleted = 0")
    int update(FinanceApply apply);

    @Update("update t_finance_apply set deleted = 1, update_time = now() where id = #{id} and deleted = 0")
    int logicDelete(@Param("id") Long id);

    /* ---------------- 银行端 M11 ---------------- */

    /**
     * 银行端：本行融资申请按状态分组计数。
     */
    @Select("select finance_status as status, count(*) as cnt from t_finance_apply " +
            "where deleted = 0 and bank_id = #{bankId} group by finance_status")
    List<Map<String, Object>> countByBank(@Param("bankId") Long bankId);

    /**
     * 银行端：本行在指定时间区间内的申请金额合计。
     */
    @Select("select coalesce(sum(amount), 0) from t_finance_apply " +
            "where deleted = 0 and bank_id = #{bankId} and create_time >= #{start} and create_time < #{end}")
    BigDecimal sumAmountByBank(@Param("bankId") Long bankId,
                               @Param("start") LocalDateTime start,
                               @Param("end") LocalDateTime end);

    /**
     * 银行端：本行按日统计申请量与金额，用于工作台趋势。
     */
    @Select("select date_format(create_time, '%Y-%m-%d') as d, count(*) as cnt, " +
            "coalesce(sum(amount), 0) as amt from t_finance_apply " +
            "where deleted = 0 and bank_id = #{bankId} and create_time >= #{start} " +
            "group by d order by d asc")
    List<Map<String, Object>> trendByBank(@Param("bankId") Long bankId, @Param("start") LocalDateTime start);

    /**
     * 银行端审核：更新状态、意见、批准金额与期限，并记录审核时间。
     */
    @Update("update t_finance_apply set finance_status = #{financeStatus}, audit_remark = #{auditRemark}, " +
            "approved_amount = #{approvedAmount}, approved_term = #{approvedTerm}, reviewed_at = now(), " +
            "update_by = #{updateBy}, update_time = now() where id = #{id} and deleted = 0 " +
            "and finance_status = #{fromStatus}")
    int updateReview(@Param("id") Long id,
                     @Param("fromStatus") Integer fromStatus,
                     @Param("financeStatus") Integer financeStatus,
                     @Param("auditRemark") String auditRemark,
                     @Param("approvedAmount") BigDecimal approvedAmount,
                     @Param("approvedTerm") Integer approvedTerm,
                     @Param("updateBy") Long updateBy);

    /**
     * 银行端获客匹配候选：本行待审核或补充材料的申请。
     */
    @Select("<script>" +
            "select " + VO_COLUMNS +
            "where f.deleted = 0 and f.bank_id = #{bankId} and f.finance_status in (20, 30) " +
            "<if test='productId != null'> and f.product_id = #{productId} </if>" +
            "order by f.create_time desc limit 200" +
            "</script>")
    List<FinanceVO> listBankCandidates(@Param("bankId") Long bankId, @Param("productId") Long productId);

    /**
     * 银行端：统计候选申请人在本行的历史获批次数。
     */
    @Select("<script>" +
            "select applicant_id as applicantId, count(*) as cnt from t_finance_apply " +
            "where deleted = 0 and bank_id = #{bankId} and finance_status in (40, 60) and applicant_id in " +
            "<foreach collection='applicantIds' item='aid' open='(' separator=',' close=')'>#{aid}</foreach> " +
            "group by applicant_id" +
            "</script>")
    List<Map<String, Object>> countApprovedGroupByApplicant(@Param("bankId") Long bankId,
                                                            @Param("applicantIds") List<Long> applicantIds);

    /**
     * 银行端删除：逻辑删除并记录删除原因。
     */
    @Update("update t_finance_apply set deleted = 1, " +
            "audit_remark = case when #{reason} is null then audit_remark else #{reason} end, " +
            "update_by = #{updateBy}, update_time = now() where id = #{id} and deleted = 0")
    int logicDeleteWithReason(@Param("id") Long id,
                              @Param("reason") String reason,
                              @Param("updateBy") Long updateBy);
}
