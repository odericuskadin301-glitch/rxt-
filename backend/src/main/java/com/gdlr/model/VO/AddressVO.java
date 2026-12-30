package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 收货地址
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddressVO {
    private String id;         //地址 ID
    private String receiver;   //收货人
    private String phone;      //联系电话
    private String province;   //省
    private String city;       //市
    private String district;   //区县
    private String detail;     //详细地址
    private Boolean isDefault; //是否默认地址
    private String createdAt;  //创建时间
}
