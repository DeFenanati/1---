package com.petplatform.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PostDTO {
    private String title;
    @NotBlank(message = "内容不能为空")
    private String content;
    private String images;
    private String topic;
}
