package com.petplatform.security;

import lombok.Data;

/**
 * 登录用户信息 - 存储在ThreadLocal中
 */
@Data
public class LoginUser {
    private Long userId;
    private String username;
    private String role;
}
