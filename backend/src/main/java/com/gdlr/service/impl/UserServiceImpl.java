package com.gdlr.service.impl;

import com.gdlr.Util.IdGenerator;
import com.gdlr.Util.UserUtil;
import com.gdlr.common.exception.BizException;
import com.gdlr.mapper.FileInfoMapper;
import com.gdlr.mapper.UserAddressMapper;
import com.gdlr.mapper.UserMapper;
import com.gdlr.model.DTO.AddAddressesForm;
import com.gdlr.model.DTO.ModPasswordForm;
import com.gdlr.model.DTO.UserInfoForm;
import com.gdlr.model.ENUMS.BizTypeEnum;
import com.gdlr.model.ENUMS.ResultCodeEnum;
import com.gdlr.model.ENUMS.UserTypeEnum;
import com.gdlr.model.VO.AddressVO;
import com.gdlr.model.VO.FileVO;
import com.gdlr.model.VO.UserVO;
import com.gdlr.model.entity.FileInfo;
import com.gdlr.model.entity.User;
import com.gdlr.model.entity.UserAddress;
import com.gdlr.security.SecurityUtils;
import com.gdlr.security.TokenRevocationService;
import com.gdlr.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final long MAX_AVATAR_SIZE = 5 * 1024 * 1024; // 5MB

    private final UserMapper userMapper;
    private final UserAddressMapper userAddressMapper;
    private final FileInfoMapper fileInfoMapper;
    private final PasswordEncoder passwordEncoder;
    private final IdGenerator idGenerator;
    private final TokenRevocationService tokenRevocationService;

    @Value("${app.upload-dir:./uploads}")
    private String uploadDir;

    @Override
    public UserVO userInfo() {
        User user = requireCurrentUser();
        return UserUtil.toUserVO(user);
    }

    @Override
    public FileVO avatar(MultipartFile file) {
        Long userId = SecurityUtils.currentUserId();
        if (file == null || file.isEmpty()) {
            throw new BizException(ResultCodeEnum.FILE_INVALID, "请选择要上传的文件");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BizException(ResultCodeEnum.FILE_INVALID, "仅支持图片文件");
        }
        if (file.getSize() > MAX_AVATAR_SIZE) {
            throw new BizException(ResultCodeEnum.FILE_INVALID, "图片大小不能超过 5MB");
        }

        // 生成存储键：avatar/yyyy/MM/uuid.ext
        String ext = extension(file.getOriginalFilename(), contentType);
        LocalDate now = LocalDate.now();
        String fileKey = String.format("%s/%d/%02d/%s%s",
                BizTypeEnum.AVATAR.getCode(), now.getYear(), now.getMonthValue(),
                UUID.randomUUID().toString().replace("-", ""), ext);

        // 保存到本地磁盘
        Path target = Paths.get(uploadDir, fileKey);
        try {
            Files.createDirectories(target.getParent());
            file.transferTo(target.toFile());
        } catch (IOException e) {
            log.error("头像保存失败 userId={}", userId, e);
            throw new BizException(ResultCodeEnum.INTERNAL_ERROR, "头像上传失败");
        }

        String url = "/uploads/" + fileKey;

        // 记录文件
        FileInfo info = new FileInfo();
        info.setId(idGenerator.nextId());
        info.setFileName(file.getOriginalFilename());
        info.setFileKey(fileKey);
        info.setFileType(contentType);
        info.setFileSize(file.getSize());
        info.setUrl(url);
        info.setBizType(BizTypeEnum.AVATAR.getCode());
        info.setUploaderId(userId);
        info.setCreateBy(userId);
        info.setCreateTime(LocalDateTime.now());
        fileInfoMapper.insert(info);

        // 更新用户头像
        userMapper.updateAvatar(userId, url);

        return toFileVO(info);
    }

    @Override
    public UserVO modUserInfo(UserInfoForm form) {
        Long userId = SecurityUtils.currentUserId();
        User user = requireCurrentUser();

        if (StringUtils.hasText(form.getNickname())) {
            user.setNickname(form.getNickname());
        }
        if (form.getRealName() != null) {
            user.setRealName(form.getRealName());
        }
        if (form.getGender() != null) {
            user.setGender(form.getGender());
        }
        if (form.getEmail() != null) {
            user.setEmail(form.getEmail());
        }
        if (StringUtils.hasText(form.getPhone())) {
            String phone = form.getPhone().trim();
            if (!phone.equals(user.getPhone()) && userMapper.countByPhoneExcluding(phone, userId) > 0) {
                throw new BizException(ResultCodeEnum.PHONE_REGISTERED);
            }
            user.setPhone(phone);
        }
        if (StringUtils.hasText(form.getUserType())) {
            user.setUserType(normalizeUserType(form.getUserType()));
        }
        // 通过文件 ID 指定头像（上传头像接口返回的 fileId）
        if (StringUtils.hasText(form.getAvatarFileId())) {
            FileInfo file = fileInfoMapper.findById(Long.valueOf(form.getAvatarFileId()));
            if (file == null) {
                throw new BizException(ResultCodeEnum.NOT_FOUND, "头像文件不存在");
            }
            user.setAvatarUrl(file.getUrl());
        }

        userMapper.updateProfile(user);
        return UserUtil.toUserVO(userMapper.findById(userId));
    }

    @Override
    public void modPassword(ModPasswordForm form) {
        Long userId = SecurityUtils.currentUserId();
        User user = requireCurrentUser();

        if (!passwordEncoder.matches(form.getOldPassword(), user.getPassword())) {
            throw new BizException(ResultCodeEnum.PASSWORD_NOT_MATCH, "原密码错误");
        }
        if (!form.getNewPassword().equals(form.getConfirmPassword())) {
            throw new BizException(ResultCodeEnum.PASSWORD_NOT_MATCH);
        }
        if (!form.getNewPassword().matches("^(?=.*[A-Za-z])(?=.*\\d).{8,20}$")) {
            throw new BizException(ResultCodeEnum.PASSWORD_WEAK);
        }
        userMapper.updatePassword(userId, passwordEncoder.encode(form.getNewPassword()));
        // 修改密码后旧令牌立即失效，新登录签发的令牌仍可用
        tokenRevocationService.revokeIssuedBefore(userId);
    }

    @Override
    public List<AddressVO> addresses() {
        Long userId = SecurityUtils.currentUserId();
        return userAddressMapper.findByUserId(userId).stream().map(this::toAddressVO).toList();
    }

    @Override
    public AddressVO addAddresses(AddAddressesForm form) {
        Long userId = SecurityUtils.currentUserId();
        int isDefault = "1".equals(form.getIsDefault()) ? 1 : 0;
        if (isDefault == 1) {
            userAddressMapper.clearDefault(userId);
        }

        UserAddress address = new UserAddress();
        address.setId(idGenerator.nextId());
        address.setUserId(userId);
        address.setReceiver(form.getReceiver());
        address.setPhone(form.getPhone());
        address.setProvince(form.getProvince());
        address.setCity(form.getCity());
        address.setDistrict(form.getDistrict());
        address.setDetail(form.getDetail());
        address.setIsDefault(isDefault);
        address.setCreateBy(userId);
        address.setCreateTime(LocalDateTime.now());
        userAddressMapper.insert(address);

        return toAddressVO(address);
    }

    @Override
    public AddressVO modAddresses(String id, AddAddressesForm form) {
        Long userId = SecurityUtils.currentUserId();
        UserAddress address = ownedAddress(userId, id);

        address.setReceiver(form.getReceiver());
        address.setPhone(form.getPhone());
        address.setProvince(form.getProvince());
        address.setCity(form.getCity());
        address.setDistrict(form.getDistrict());
        address.setDetail(form.getDetail());

        int isDefault = "1".equals(form.getIsDefault()) ? 1 : 0;
        if (isDefault == 1) {
            userAddressMapper.clearDefault(userId);
        }
        address.setIsDefault(isDefault);
        userAddressMapper.update(address);

        return toAddressVO(address);
    }

    @Override
    public AddressVO deleteAddress(String id) {
        Long userId = SecurityUtils.currentUserId();
        UserAddress address = ownedAddress(userId, id);
        userAddressMapper.deleteById(address.getId());
        return toAddressVO(address);
    }

    @Override
    public void setDefaultAddress(String id) {
        Long userId = SecurityUtils.currentUserId();
        UserAddress address = ownedAddress(userId, id);
        userAddressMapper.clearDefault(userId);
        userAddressMapper.setDefault(address.getId());
    }

    /* ---------------- 私有辅助 ---------------- */

    /** 获取当前登录用户实体，不存在则抛异常。 */
    private User requireCurrentUser() {
        Long userId = SecurityUtils.currentUserId();
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "用户不存在");
        }
        return user;
    }

    /** 校验地址属于当前用户，避免越权操作他人数据。 */
    private UserAddress ownedAddress(Long userId, String id) {
        Long addressId;
        try {
            addressId = Long.valueOf(id);
        } catch (NumberFormatException e) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "地址 ID 不合法");
        }
        UserAddress address = userAddressMapper.findById(addressId);
        if (address == null || !userId.equals(address.getUserId())) {
            throw new BizException(ResultCodeEnum.FORBIDDEN_DATA);
        }
        return address;
    }

    private AddressVO toAddressVO(UserAddress a) {
        AddressVO vo = new AddressVO();
        vo.setId(String.valueOf(a.getId()));
        vo.setReceiver(a.getReceiver());
        vo.setPhone(a.getPhone());
        vo.setProvince(a.getProvince());
        vo.setCity(a.getCity());
        vo.setDistrict(a.getDistrict());
        vo.setDetail(a.getDetail());
        vo.setIsDefault(Integer.valueOf(1).equals(a.getIsDefault()));
        vo.setCreatedAt(a.getCreateTime() == null ? null : a.getCreateTime().format(DATE_TIME));
        return vo;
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

    /** 用户类型统一按枚举归一到大写编码，兼容前端传入的小写值。 */
    private String normalizeUserType(String raw) {
        String value = raw.trim();
        for (UserTypeEnum type : UserTypeEnum.values()) {
            if (type.getCode().equalsIgnoreCase(value) || type.name().equalsIgnoreCase(value)) {
                return type.getCode();
            }
        }
        throw new BizException(ResultCodeEnum.PARAM_INVALID, "用户类型不合法：" + raw);
    }

    private String extension(String originalName, String contentType) {        if (StringUtils.hasText(originalName)) {
            int i = originalName.lastIndexOf('.');
            if (i >= 0 && i < originalName.length() - 1) {
                return originalName.substring(i).toLowerCase();
            }
        }
        if (contentType != null) {
            switch (contentType) {
                case "image/jpeg":
                    return ".jpg";
                case "image/png":
                    return ".png";
                case "image/gif":
                    return ".gif";
                case "image/webp":
                    return ".webp";
                default:
                    break;
            }
        }
        return ".bin";
    }
}
