package com.petplatform.service;

import com.petplatform.dto.LoginDTO;
import com.petplatform.dto.RegisterDTO;
import com.petplatform.vo.LoginVO;

/**
 * 认证服务接口
 */
public interface AuthService {

    /**
     * 用户登录
     */
    LoginVO login(LoginDTO dto);

    /**
     * 用户注册
     */
    void register(RegisterDTO dto);

    /**
     * 用户登出
     */
    void logout();
}
