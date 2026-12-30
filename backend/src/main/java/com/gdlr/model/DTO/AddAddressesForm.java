package com.gdlr.model.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AddAddressesForm {
    @NotBlank(message = "收获人姓名不能为空")
    private String receiver;
    @NotBlank(message = "联系电话不能为空")
    private String phone;
    @NotBlank(message = "省不能为空")
    private String province;
    @NotBlank(message = "市不能为空")
    private String city;
    @NotBlank(message = "区县不能为空")
    private String district;
    @NotBlank(message = "详细地址不能为空")
    private String detail;
    private String isDefault;
}
