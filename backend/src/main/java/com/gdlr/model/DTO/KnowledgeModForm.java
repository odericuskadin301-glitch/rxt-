package com.gdlr.model.DTO;

import lombok.Data;

/**
 * M04-07 修改农业知识请求体：字段与新增接口一致，未传字段保持不变。
 */
@Data
public class KnowledgeModForm {
    private String title;
    private String categoryId;
    private String summary;
    private String content;
    private String coverFileId;
    private Boolean submit;
}
