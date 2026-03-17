package com.petplatform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductDTO {
    @NotBlank(message = "商品名称不能为空")
    private String name;
    private String description;
    private Long categoryId;
    private String coverImage;
    private String images;
    @NotNull(message = "价格不能为空")
    private BigDecimal price;
    private BigDecimal originalPrice;
    @NotNull(message = "库存不能为空")
    private Integer stock;
}
