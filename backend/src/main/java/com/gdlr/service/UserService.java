package com.gdlr.service;

import com.gdlr.model.DTO.AddAddressesForm;
import com.gdlr.model.DTO.ModPasswordForm;
import com.gdlr.model.DTO.UserInfoForm;
import com.gdlr.model.VO.AddressVO;
import com.gdlr.model.VO.FileVO;
import com.gdlr.model.VO.UserVO;
import jakarta.validation.Valid;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface UserService {
    UserVO userInfo();

    FileVO avatar(MultipartFile file);

    UserVO modUserInfo(UserInfoForm form);

    void modPassword(@Valid ModPasswordForm form);

    List<AddressVO> addresses();

    AddressVO addAddresses(AddAddressesForm form);

    AddressVO modAddresses(String id, AddAddressesForm form);

    AddressVO deleteAddress(String id);

    void setDefaultAddress(String id);
}
