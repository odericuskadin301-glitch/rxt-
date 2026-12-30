package com.gdlr.service.impl;

import com.gdlr.Util.IdGenerator;
import com.gdlr.common.exception.BizException;
import com.gdlr.mapper.FileInfoMapper;
import com.gdlr.model.ENUMS.BizTypeEnum;
import com.gdlr.model.ENUMS.ResultCodeEnum;
import com.gdlr.model.VO.FileVO;
import com.gdlr.model.entity.FileInfo;
import com.gdlr.security.SecurityUtils;
import com.gdlr.service.FileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.UUID;

/**
 * M13-01 ~ M13-03 文件上传、文件信息与文件下载实现。
 * <p>按接口文档要求校验真实文件类型（读取文件头，不信任扩展名），
 * 图片限制 jpg/png/webp 且不超过 10MB，文档限制 pdf/doc/docx 且不超过 20MB，
 * 存储路径按业务类型与日期分目录：{bizType}/{yyyy}/{MM}/{uuid}.{ext}。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final long MAX_IMAGE_SIZE = 10L * 1024 * 1024;
    private static final long MAX_DOC_SIZE = 20L * 1024 * 1024;
    /** 读取文件头用于识别真实类型的字节数 */
    private static final int HEAD_BYTES = 16;

    private static final String TYPE_JPEG = "image/jpeg";
    private static final String TYPE_PNG = "image/png";
    private static final String TYPE_WEBP = "image/webp";
    private static final String TYPE_PDF = "application/pdf";
    private static final String TYPE_DOC = "application/msword";
    private static final String TYPE_DOCX = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";

    /** MIME 类型 → 存储扩展名，扩展名由真实类型决定，不取客户端文件名 */
    private static final Map<String, String> EXTENSIONS = Map.of(
            TYPE_JPEG, ".jpg",
            TYPE_PNG, ".png",
            TYPE_WEBP, ".webp",
            TYPE_PDF, ".pdf",
            TYPE_DOC, ".doc",
            TYPE_DOCX, ".docx");

    private final FileInfoMapper fileInfoMapper;
    private final IdGenerator idGenerator;

    @Value("${app.upload-dir:./uploads}")
    private String uploadDir;

    /* ---------------- M13-01 文件上传 ---------------- */

    @Override
    public FileVO upload(MultipartFile file, String bizType) {
        Long userId = SecurityUtils.currentUserId();
        if (file == null || file.isEmpty()) {
            throw new BizException(ResultCodeEnum.FILE_INVALID, "请选择要上传的文件");
        }

        String biz = normalizeBizType(bizType);
        String contentType = detectContentType(readHead(file));
        if (contentType == null) {
            throw new BizException(ResultCodeEnum.FILE_INVALID, "仅支持 jpg/png/webp 图片或 pdf/doc/docx 文档");
        }
        boolean image = contentType.startsWith("image/");
        if (BizTypeEnum.AVATAR.getCode().equals(biz) && !image) {
            throw new BizException(ResultCodeEnum.FILE_INVALID, "头像仅支持图片文件");
        }
        long maxSize = image ? MAX_IMAGE_SIZE : MAX_DOC_SIZE;
        if (file.getSize() > maxSize) {
            throw new BizException(ResultCodeEnum.FILE_INVALID,
                    image ? "图片大小不能超过 10MB" : "文档大小不能超过 20MB");
        }

        // 存储键：bizType/yyyy/MM/uuid.ext
        LocalDate now = LocalDate.now();
        String fileKey = String.format("%s/%d/%02d/%s%s", biz, now.getYear(), now.getMonthValue(),
                UUID.randomUUID().toString().replace("-", ""), EXTENSIONS.get(contentType));
        Path target = resolveUploadPath(fileKey);
        try {
            Files.createDirectories(target.getParent());
            file.transferTo(target.toFile());
        } catch (IOException e) {
            log.error("文件保存失败 userId={}, fileKey={}", userId, fileKey, e);
            throw new BizException(ResultCodeEnum.INTERNAL_ERROR, "文件上传失败");
        }

        FileInfo info = new FileInfo();
        info.setId(idGenerator.nextId());
        info.setFileName(file.getOriginalFilename() == null ? "未命名文件" : file.getOriginalFilename());
        info.setFileKey(fileKey);
        info.setFileType(contentType);
        info.setFileSize(file.getSize());
        info.setUrl("/uploads/" + fileKey);
        info.setBizType(biz);
        info.setUploaderId(userId);
        info.setCreateBy(userId);
        info.setCreateTime(LocalDateTime.now());
        fileInfoMapper.insert(info);

        return toFileVO(info);
    }

    /* ---------------- M13-02 文件信息 ---------------- */

    @Override
    public FileVO info(String id) {
        return toFileVO(requireFile(id));
    }

    /* ---------------- M13-03 文件下载 ---------------- */

    @Override
    public FileDownload download(String id) {
        FileInfo info = requireFile(id);
        Path path = resolveUploadPath(info.getFileKey());
        Resource resource = new FileSystemResource(path);
        if (!resource.exists() || !resource.isReadable()) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "文件不存在");
        }
        String contentType = StringUtils.hasText(info.getFileType())
                ? info.getFileType() : "application/octet-stream";
        long size = info.getFileSize() == null ? 0L : info.getFileSize();
        return new FileDownload(resource, info.getFileName(), contentType, size);
    }

    /* ---------------- 私有辅助 ---------------- */

    private FileInfo requireFile(String id) {
        Long fileId;
        try {
            fileId = Long.valueOf(id);
        } catch (NumberFormatException e) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "文件 ID 不合法");
        }
        FileInfo info = fileInfoMapper.findById(fileId);
        if (info == null) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "文件不存在");
        }
        return info;
    }

    /** 归一化业务类型：允许传枚举名（GOODS）或枚举编码（goods），统一落库为编码。 */
    private String normalizeBizType(String bizType) {
        if (!StringUtils.hasText(bizType)) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "文件业务类型不能为空");
        }
        String raw = bizType.trim();
        for (BizTypeEnum type : BizTypeEnum.values()) {
            if (type.name().equalsIgnoreCase(raw) || type.getCode().equalsIgnoreCase(raw)) {
                return type.getCode();
            }
        }
        throw new BizException(ResultCodeEnum.PARAM_INVALID, "文件业务类型不合法");
    }

    private byte[] readHead(MultipartFile file) {
        try (InputStream in = file.getInputStream()) {
            return in.readNBytes(HEAD_BYTES);
        } catch (IOException e) {
            throw new BizException(ResultCodeEnum.INTERNAL_ERROR, "读取上传文件失败");
        }
    }

    /** 按文件头识别真实类型，无法识别返回 null。 */
    private String detectContentType(byte[] head) {
        if (matches(head, 0, new int[]{0xFF, 0xD8, 0xFF})) {
            return TYPE_JPEG;
        }
        if (matches(head, 0, new int[]{0x89, 0x50, 0x4E, 0x47})) {
            return TYPE_PNG;
        }
        if (matches(head, 0, new int[]{'R', 'I', 'F', 'F'})
                && matches(head, 8, new int[]{'W', 'E', 'B', 'P'})) {
            return TYPE_WEBP;
        }
        if (matches(head, 0, new int[]{'%', 'P', 'D', 'F'})) {
            return TYPE_PDF;
        }
        // OLE2 复合文档：doc/xls/ppt 共用，本接口只允许 doc
        if (matches(head, 0, new int[]{0xD0, 0xCF, 0x11, 0xE0, 0xA1, 0xB1, 0x1A, 0xE1})) {
            return TYPE_DOC;
        }
        // ZIP 容器：docx 为 ZIP 包
        if (matches(head, 0, new int[]{0x50, 0x4B, 0x03, 0x04})) {
            return TYPE_DOCX;
        }
        return null;
    }

    private boolean matches(byte[] data, int offset, int[] signature) {
        if (data.length < offset + signature.length) {
            return false;
        }
        for (int i = 0; i < signature.length; i++) {
            if ((data[offset + i] & 0xFF) != signature[i]) {
                return false;
            }
        }
        return true;
    }

    /** 拼接上传目录下的路径，并阻止越界访问。 */
    private Path resolveUploadPath(String fileKey) {
        Path root = Paths.get(uploadDir).toAbsolutePath().normalize();
        Path path = root.resolve(fileKey).normalize();
        if (!path.startsWith(root)) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "文件不存在");
        }
        return path;
    }

    private FileVO toFileVO(FileInfo f) {
        FileVO vo = new FileVO();
        vo.setFileId(String.valueOf(f.getId()));
        vo.setFileName(f.getFileName());
        vo.setFileType(f.getFileType());
        vo.setFileSize(f.getFileSize());
        vo.setUrl(f.getUrl());
        vo.setBizType(f.getBizType());
        vo.setUploadedAt(f.getCreateTime() == null ? null : f.getCreateTime().format(DATE_TIME));
        return vo;
    }
}
