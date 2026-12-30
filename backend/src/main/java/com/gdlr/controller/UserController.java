package com.gdlr.controller;

import com.gdlr.common.api.Result;
import com.gdlr.model.DTO.AddAddressesForm;
import com.gdlr.model.DTO.ModPasswordForm;
import com.gdlr.model.DTO.UserInfoForm;
import com.gdlr.model.VO.AddressVO;
import com.gdlr.model.VO.FileVO;
import com.gdlr.model.VO.UserVO;
import com.gdlr.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.List;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;


    //登录用户 M01-08 获取当前用户信息
    @GetMapping("/me")
    public Result<UserVO> info(){
        UserVO vo = userService.userInfo();
        return Result.ok(vo);
    }

    //登录用户 M01-09 修改个人资料
    @PutMapping("/me")
    public Result<UserVO> modUserInfo(@Valid @RequestBody UserInfoForm form){
        UserVO vo = userService.modUserInfo(form);
        return Result.ok(vo);
    }


    //登录用户 M01-10 上传头像
    @PostMapping("/me/avatar")
    public Result<FileVO> avatar(@RequestParam("file")MultipartFile file){
        FileVO vo = userService.avatar(file);
        return Result.ok(vo);
    }

    //登录用户 M01-11 修改登录密码
    @PutMapping("/me/password")
    public Result<Object> modPassword(@Valid @RequestBody ModPasswordForm form){
        userService.modPassword(form);
        return Result.ok(null);
    }

    //登录用户 M01-12 收货地址列表
    @GetMapping("/me/addresses")
    public Result<List<AddressVO>> address(){
        return Result.ok(userService.addresses());
    }

    //登录用户 M01-13 新增收货地址
    @PostMapping("/me/addresses")
    public Result<AddressVO> addAddress(@Valid @RequestBody AddAddressesForm form){
        return Result.ok(userService.addAddresses(form));
    }

    //登录用户 M01-14 修改收货地址
    @PutMapping("/me/addresses/{id}")
    public Result<AddressVO> modAddress(@PathVariable("id") String id, @Valid @RequestBody AddAddressesForm form){
        return Result.ok(userService.modAddresses(id, form));
    }

    //登录用户 M01-15 删除收货地址
    @DeleteMapping("/me/addresses/{id}")
    public Result<AddressVO> deleteAddress(@PathVariable("id") String id){
        AddressVO vo = userService.deleteAddress(id);
        return Result.ok(vo);
    }

    //登录用户 M01-16 设置默认地址
    @PutMapping("/me/addresses/{id}/default")
    public Result<Object> setDefaultAddress(@PathVariable("id") String id){
        userService.setDefaultAddress(id);
        return Result.ok(null);
    }

    //

}
