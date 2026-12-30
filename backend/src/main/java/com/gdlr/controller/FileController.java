package com.gdlr.controller;

import com.gdlr.common.api.Result;
import com.gdlr.model.VO.FileVO;
import com.gdlr.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;

/**
 * M13-01 ~ M13-03 通用文件能力。
 */
@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    //登录用户 M13-01 文件上传
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<FileVO> upload(@RequestParam("file") MultipartFile file,
                                 @RequestParam("bizType") String bizType) {
        return Result.ok(fileService.upload(file, bizType));
    }

    //登录用户 M13-02 文件信息
    @GetMapping("/{id}")
    public Result<FileVO> info(@PathVariable("id") String id) {
        return Result.ok(fileService.info(id));
    }

    //登录用户 M13-03 文件下载，返回二进制流
    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable("id") String id) {
        FileService.FileDownload file = fileService.download(id);
        String disposition = ContentDisposition.attachment()
                .filename(file.fileName(), StandardCharsets.UTF_8)
                .build()
                .toString();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition)
                .contentType(MediaType.parseMediaType(file.contentType()))
                .contentLength(file.size())
                .body(file.resource());
    }
}
