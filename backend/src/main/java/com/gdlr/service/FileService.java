package com.gdlr.service;

import com.gdlr.model.VO.FileVO;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

/**
 * M13-01 ~ M13-03 文件上传、文件信息与文件下载。
 * <p>采用“先上传后引用”的方式：业务接口只保存返回的 fileId 与必要快照。
 */
public interface FileService {

    /** M13-01 上传文件，bizType 见 BizTypeEnum。 */
    FileVO upload(MultipartFile file, String bizType);

    /** M13-02 查询文件元信息。 */
    FileVO info(String id);

    /** M13-03 读取文件二进制，供 Controller 组装下载响应。 */
    FileDownload download(String id);

    /**
     * 下载所需的资源与响应头信息。
     *
     * @param resource    文件资源
     * @param fileName    原始文件名
     * @param contentType 实际 MIME 类型
     * @param size        文件大小（字节）
     */
    record FileDownload(Resource resource, String fileName, String contentType, long size) {
    }
}
