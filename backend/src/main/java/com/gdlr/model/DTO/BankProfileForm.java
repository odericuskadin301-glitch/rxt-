package com.gdlr.model.DTO;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * M11-08 银行资料修改请求体。
 * <p>机构名称与统一社会信用代码由管理员维护，不在此接口范围内。
 */
@Data
public class BankProfileForm {
    /** 机构 Logo 文件 ID */
    private String logoFileId;

    @Size(max = 30, message = "联系人最多 30 字")
    private String contactName;

    @Size(max = 20, message = "联系电话最多 20 字")
    private String contactPhone;

    @Size(max = 200, message = "机构地址最多 200 字")
    private String address;

    @Size(max = 1000, message = "机构简介最多 1000 字")
    private String introduction;
}
