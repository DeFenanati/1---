package com.petplatform.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserVO {
    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private String phone;
    private String email;
    private String role;
    private Integer gender;
    private String bio;
    private String address;
    private Integer status;
    private LocalDateTime lastLoginTime;
    private LocalDateTime createdTime;
}
