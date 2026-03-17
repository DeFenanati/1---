package com.petplatform.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AdoptionApplyDTO {
    @NotBlank(message = "真实姓名不能为空")
    private String realName;
    @NotBlank(message = "联系电话不能为空")
    private String phone;
    private String reason;
    private String experience;
    private String livingCondition;
}
