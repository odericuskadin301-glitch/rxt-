package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文件上传后的返回结构
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FileVO {
    private String fileId;     //文件 ID，后续业务接口提交该值
    private String fileName;   //原始文件名
    private String fileType;   //MIME 类型，如 image/jpeg
    private Long fileSize;     //文件大小，单位字节
    private String url;        //可访问地址（相对路径或 CDN 地址）
    private String bizType;    //文件业务类型，见 BizTypeEnum
    private String uploadedAt; //上传时间
}
