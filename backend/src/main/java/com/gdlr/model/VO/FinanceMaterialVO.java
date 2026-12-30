package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 融资材料
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FinanceMaterialVO {
    private String id;           //材料 ID
    private String financeId;    //融资 ID
    private String materialType; //材料类型：ID_CARD 身份证、LAND_CONTRACT 土地承包合同、INCOME_PROOF 收入证明、BANK_FLOW 银行流水、OTHER 其他
    private String fileName;     //文件名
    private String fileId;       //文件 ID
    private String url;          //访问地址
    private String uploadedAt;   //上传时间
}
