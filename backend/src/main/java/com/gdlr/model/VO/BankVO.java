package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 银行/融资机构
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BankVO {
    private String id;            //银行 ID
    private String name;          //银行名称
    private String logoUrl;       //机构 Logo
    private String creditCode;    //统一社会信用代码
    private String contactName;   //联系人
    private String contactPhone;  //联系电话
    private String address;       //机构地址
    private String introduction;  //机构简介
    private Integer productCount; //在售融资产品数量
    private Integer status;       //状态：1 正常、0 停用
}
