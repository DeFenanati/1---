package com.petplatform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ServiceDTO {
    @NotBlank(message = "服务标题不能为空")
    private String title;
    private String description;
    private Long categoryId;
    private String coverImage;
    private String images;
    @NotNull(message = "价格不能为空")
    private BigDecimal price;
    private String priceUnit;
    private String serviceArea;
    private String serviceType;
    private Integer duration;
}
