package com.gdlr.service.impl;

import com.gdlr.Util.IdGenerator;
import com.gdlr.common.web.ClientIpHolder;
import com.gdlr.mapper.OperationLogMapper;
import com.gdlr.mapper.UserMapper;
import com.gdlr.model.entity.OperationLog;
import com.gdlr.model.entity.User;
import com.gdlr.security.LoginUser;
import com.gdlr.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 操作日志写入实现。日志失败不能影响业务，统一吞掉异常并记录 warn。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OperationLogServiceImpl implements OperationLogService {

    /** 未登录请求（如登录、注册）在日志中的角色标识 */
    private static final String ANONYMOUS_ROLE = "ANONYMOUS";
    private static final int USER_NAME_MAX_LENGTH = 30;
    private static final int PATH_MAX_LENGTH = 200;
    private static final int ERROR_MSG_MAX_LENGTH = 500;

    private final OperationLogMapper operationLogMapper;
    private final UserMapper userMapper;
    private final IdGenerator idGenerator;

    @Override
    public void record(String operation, String method, String path, long costMs,
                       String result, String errorMsg) {
        try {
            OperationLog entry = new OperationLog();
            entry.setId(idGenerator.nextId());

            LoginUser user = currentUserOrNull();
            if (user == null) {
                entry.setUserId(0L);
                entry.setUserName("匿名");
                entry.setRole(ANONYMOUS_ROLE);
            } else {
                Long userId = Long.valueOf(user.userId());
                entry.setUserId(userId);
                entry.setRole(StringUtils.hasText(user.role()) ? user.role() : ANONYMOUS_ROLE);
                User dbUser = userMapper.findById(userId);
                if (dbUser == null) {
                    entry.setUserName(truncate(user.userId()));
                } else if (StringUtils.hasText(dbUser.getNickname())) {
                    entry.setUserName(truncate(dbUser.getNickname()));
                } else {
                    entry.setUserName(truncate(dbUser.getUsername()));
                }
            }

            entry.setOperation(operation);
            entry.setMethod(method);
            entry.setPath(truncate(path, PATH_MAX_LENGTH));
            entry.setIp(ClientIpHolder.getOrEmpty());
            entry.setCostMs((int) Math.min(costMs, Integer.MAX_VALUE));
            entry.setResult(result);
            entry.setErrorMsg(truncate(errorMsg, ERROR_MSG_MAX_LENGTH));
            operationLogMapper.insert(entry);
        } catch (Exception e) {
            log.warn("操作日志写入失败: {} {} {}", method, path, e.getMessage());
        }
    }

    private LoginUser currentUserOrNull() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser loginUser) {
            return loginUser;
        }
        return null;
    }

    private String truncate(String value) {
        return truncate(value, USER_NAME_MAX_LENGTH);
    }

    private String truncate(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }
}
