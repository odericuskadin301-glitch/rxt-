package com.gdlr.mapper;

import com.gdlr.model.entity.FinanceProduct;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 融资产品表 t_finance_product
 */
@Mapper
public interface FinanceProductMapper {

    @Select("select * from t_finance_product where bank_id = #{bankId} and deleted = 0 and status = 1 " +
            "order by id asc")
    List<FinanceProduct> listByBankId(@Param("bankId") Long bankId);

    @Select("select * from t_finance_product where id = #{id} and deleted = 0")
    FinanceProduct findById(@Param("id") Long id);
}
