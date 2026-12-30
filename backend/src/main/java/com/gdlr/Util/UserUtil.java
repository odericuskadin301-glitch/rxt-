package com.gdlr.Util;

import com.gdlr.model.ENUMS.RoleEnum;
import com.gdlr.model.VO.UserVO;
import com.gdlr.model.entity.User;

import java.time.format.DateTimeFormatter;

public final class UserUtil {
    private static final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private UserUtil(){}

    public static UserVO toUserVO(User user){
        UserVO vo = new UserVO();
        vo.setId(String.valueOf(user.getId()));
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setRealName(user.getRealName());
        vo.setAvatarUrl(user.getAvatarUrl());
        vo.setPhone(user.getPhone());
        vo.setEmail(user.getEmail());
        vo.setRole(user.getRole());
        vo.setRoleName(EnumUtil.fromCode(RoleEnum.class,user.getRole()).map(RoleEnum::getDesc).orElse(user.getRole()));
        vo.setUserType(user.getUserType());
        vo.setGender(user.getGender());
        vo.setStatus(user.getStatus());
        vo.setExpertId(user.getExpertId() == null ? null : user.getExpertId().toString());
        vo.setBankId(user.getBankId() == null || user.getBankId() == 0L ? null : user.getBankId().toString());
        vo.setCreatedAt(user.getCreateTime().format(dateTimeFormatter));
        vo.setLastLoginAt(user.getLastLoginAt() == null ? null : user.getLastLoginAt().format(dateTimeFormatter));
        return vo;
    }
}
