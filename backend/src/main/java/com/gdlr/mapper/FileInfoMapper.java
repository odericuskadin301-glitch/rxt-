package com.gdlr.mapper;

import com.gdlr.model.entity.FileInfo;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 文件表 t_file
 */
@Mapper
public interface FileInfoMapper {

    @Insert("insert into t_file (id, file_name, file_key, file_type, file_size, url, biz_type, uploader_id, create_by, create_time) " +
            "values (#{id}, #{fileName}, #{fileKey}, #{fileType}, #{fileSize}, #{url}, #{bizType}, #{uploaderId}, #{createBy}, now())")
    int insert(FileInfo file);

    @Select("select * from t_file where id = #{id} and deleted = 0")
    FileInfo findById(Long id);
}
