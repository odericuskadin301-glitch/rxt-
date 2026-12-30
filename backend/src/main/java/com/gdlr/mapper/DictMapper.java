package com.gdlr.mapper;

import com.gdlr.model.entity.Dict;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 字典表 t_dict
 */
@Mapper
public interface DictMapper {

    @Select("select * from t_dict where dict_type = #{dictType} and status = 1 and deleted = 0 " +
            "order by sort asc, id asc")
    List<Dict> listByType(@Param("dictType") String dictType);

    @Insert("insert into t_dict (id, dict_type, dict_code, dict_name, sort, extra, status, create_by, " +
            "create_time, update_by, update_time, deleted) " +
            "values (#{id}, #{dictType}, #{dictCode}, #{dictName}, #{sort}, #{extra}, 1, #{createBy}, " +
            "now(), #{updateBy}, now(), 0)")
    int insert(Dict dict);

    /**
     * M12-15 整体覆盖保存：先移除该类型下的全部旧字典项。
     * <p>唯一键 uk_dict_type_code 不含 deleted，逻辑删除后再插入相同编码会冲突，故这里物理删除。
     */
    @Update("delete from t_dict where dict_type = #{dictType}")
    int deleteByType(@Param("dictType") String dictType);
}
