package com.gdlr.mapper;

import com.gdlr.model.VO.FinanceMaterialVO;
import com.gdlr.model.entity.FinanceMaterial;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 融资材料表 t_finance_material
 */
@Mapper
public interface FinanceMaterialMapper {

    @Select("select id as id, finance_id as financeId, material_type as materialType, file_id as fileId, " +
            "file_name as fileName, url as url, " +
            "date_format(create_time, '%Y-%m-%d %H:%i:%s') as uploadedAt " +
            "from t_finance_material where finance_id = #{financeId} and deleted = 0 order by create_time asc")
    List<FinanceMaterialVO> listByFinanceId(@Param("financeId") Long financeId);

    @Select("select * from t_finance_material where id = #{id} and deleted = 0")
    FinanceMaterial findById(@Param("id") Long id);

    @Select("select material_type from t_finance_material where finance_id = #{financeId} and deleted = 0")
    List<String> listMaterialTypes(@Param("financeId") Long financeId);

    @Insert("insert into t_finance_material (id, finance_id, material_type, file_id, file_name, url, " +
            "create_by, create_time, update_time, deleted) " +
            "values (#{id}, #{financeId}, #{materialType}, #{fileId}, #{fileName}, #{url}, " +
            "#{createBy}, now(), now(), 0)")
    int insert(FinanceMaterial material);

    @Update("update t_finance_material set deleted = 1, update_time = now() where id = #{id} and deleted = 0")
    int logicDelete(@Param("id") Long id);

    /**
     * 替换同类型材料时移除旧记录。
     */
    @Update("update t_finance_material set deleted = 1, update_time = now() " +
            "where finance_id = #{financeId} and material_type = #{materialType} and deleted = 0")
    int logicDeleteByType(@Param("financeId") Long financeId,
                          @Param("materialType") String materialType);
}
