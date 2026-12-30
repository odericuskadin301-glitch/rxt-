package com.gdlr.model.DTO;

import lombok.Data;

import java.util.List;

/**
 * M06-13 修改提问请求体：字段与提交问题一致，未传字段保持不变。
 */
@Data
public class QaModForm {
    private String title;
    private String content;
    private List<String> imageFileIds;
    private String fieldCode;
    private String expertId;
}
