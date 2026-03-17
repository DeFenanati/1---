package com.petplatform.dto;

import lombok.Data;

@Data
public class UserUpdateDTO {
    private String nickname;
    private String phone;
    private String email;
    private Integer gender;
    private String bio;
    private String address;
    private String avatar;
}
