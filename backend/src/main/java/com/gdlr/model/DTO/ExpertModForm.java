package com.gdlr.model.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * M06-06 修改我的专家资料请求体。
 */
@Data
public class ExpertModForm {
    @NotBlank(message = "对外展示姓名不能为空")
    private String name;

    @NotBlank(message = "专业领域编码不能为空")
    private String fieldCode;

    private String title;
    private String organization;
    private String province;
    private String city;

    @NotBlank(message = "个人简介不能为空")
    @Size(min = 20, max = 500, message = "个人简介长度需为 20-500 字")
    private String introduction;

    /** 服务方式：ONLINE / OFFLINE */
    private List<String> serviceModes;

    /** 头像文件 ID */
    private String avatarFileId;
}
