package com.petplatform.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ProductVO {
    private Long id;
    private Long providerId;
    private String providerName;
    private Long categoryId;
    private String categoryName;
    private String name;
    private String description;
    private String coverImage;
    private String images;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Integer stock;
    private Integer salesCount;
    private BigDecimal ratingAvg;
    private Integer ratingCount;
    private Integer status;
    private String rejectReason;
    private LocalDateTime createdTime;
    private Boolean isFavorited;
}
