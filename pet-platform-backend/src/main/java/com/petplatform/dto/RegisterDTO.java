package com.petplatform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class RegisterDTO {
    @NotBlank(message = "用户名不能为空")
    private String username;
    @NotBlank(message = "密码不能为空")
    private String password;
    @NotBlank(message = "角色不能为空")
    @Pattern(regexp = "pet_owner|service_provider", message = "角色只能是pet_owner或service_provider")
    private String role;
    private String nickname;
    private String phone;
    private String email;
}
