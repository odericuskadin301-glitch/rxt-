package com.gdlr.service;

import com.gdlr.common.api.PageResult;
import com.gdlr.model.DTO.AdminBankCreateForm;
import com.gdlr.model.DTO.AdminBankPageForm;
import com.gdlr.model.DTO.AdminBankUpdateForm;
import com.gdlr.model.DTO.AdminExpertCreateForm;
import com.gdlr.model.DTO.AdminExpertUpdateForm;
import com.gdlr.model.DTO.AdminUserPasswordForm;
import com.gdlr.model.DTO.AdminUserStatusForm;
import com.gdlr.model.DTO.AdminUserUpdateForm;
import com.gdlr.model.DTO.DictSaveForm;
import com.gdlr.model.QUERY.ExpertQuery;
import com.gdlr.model.QUERY.LogQuery;
import com.gdlr.model.QUERY.UserQuery;
import com.gdlr.model.VO.BankVO;
import com.gdlr.model.VO.ExpertVO;
import com.gdlr.model.VO.LogVO;
import com.gdlr.model.VO.StatisticsVO;
import com.gdlr.model.VO.UserVO;
import jakarta.validation.Valid;

/**
 * M12 平台管理：统计、用户、专家、银行账号、字典与操作日志。
 */
public interface AdminService {

    /* ---------------- M12-01 平台概览统计 ---------------- */

    StatisticsVO statistics();

    /* ---------------- M12-02 ~ M12-07 后台用户 ---------------- */

    PageResult<UserVO> users(UserQuery query);

    UserVO userDetail(String id);

    UserVO updateUser(String id, @Valid AdminUserUpdateForm form);

    void updateUserStatus(String id, @Valid AdminUserStatusForm form);

    /** 重置密码；未指定新密码时返回生成的初始密码，否则返回 null。 */
    String resetPassword(String id, @Valid AdminUserPasswordForm form);

    void deleteUser(String id);

    /* ---------------- M12-08 ~ M12-11 专家账号 ---------------- */

    PageResult<ExpertVO> experts(ExpertQuery query);

    ExpertVO createExpert(@Valid AdminExpertCreateForm form);

    ExpertVO updateExpert(String id, @Valid AdminExpertUpdateForm form);

    void deleteExpert(String id);

    /* ---------------- M12-16 ~ M12-19 银行账号 ---------------- */

    PageResult<BankVO> banks(AdminBankPageForm form);

    BankVO createBank(@Valid AdminBankCreateForm form);

    BankVO updateBank(String id, @Valid AdminBankUpdateForm form);

    void deleteBank(String id);

    /* ---------------- M12-15 字典维护 ---------------- */

    void saveDict(String type, @Valid DictSaveForm form);

    /* ---------------- M12-14 操作日志 ---------------- */

    PageResult<LogVO> logs(LogQuery query);
}
