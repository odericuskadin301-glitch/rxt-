package com.gdlr.controller;

import com.gdlr.common.api.PageResult;
import com.gdlr.common.api.Result;
import com.gdlr.model.DTO.AdminUserPasswordForm;
import com.gdlr.model.DTO.AdminUserStatusForm;
import com.gdlr.model.DTO.AdminUserUpdateForm;
import com.gdlr.model.QUERY.UserQuery;
import com.gdlr.model.VO.UserVO;
import com.gdlr.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * M12-02 ~ M12-07 后台用户管理。
 */
@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminService adminService;

    //ADMIN M12-02 后台用户分页
    @GetMapping("/page")
    public Result<PageResult<UserVO>> page(UserQuery query) {
        return Result.ok(adminService.users(query));
    }

    //ADMIN M12-03 后台用户详情
    @GetMapping("/{id}")
    public Result<UserVO> detail(@PathVariable("id") String id) {
        return Result.ok(adminService.userDetail(id));
    }

    //ADMIN M12-04 后台用户修改
    @PutMapping("/{id}")
    public Result<UserVO> update(@PathVariable("id") String id,
                                 @Valid @RequestBody AdminUserUpdateForm form) {
        return Result.ok(adminService.updateUser(id, form));
    }

    //ADMIN M12-05 启用/禁用用户
    @PutMapping("/{id}/status")
    public Result<Object> status(@PathVariable("id") String id,
                                 @Valid @RequestBody AdminUserStatusForm form) {
        adminService.updateUserStatus(id, form);
        return Result.ok(null);
    }

    //ADMIN M12-06 重置用户密码，未指定新密码时返回初始密码
    @PutMapping("/{id}/password")
    public Result<String> resetPassword(@PathVariable("id") String id,
                                        @RequestBody(required = false) @Valid AdminUserPasswordForm form) {
        return Result.ok(adminService.resetPassword(id, form));
    }

    //ADMIN M12-07 删除用户
    @DeleteMapping("/{id}")
    public Result<Object> delete(@PathVariable("id") String id) {
        adminService.deleteUser(id);
        return Result.ok(null);
    }
}
