package com.petplatform.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ServiceVO {
    private Long id;
    private Long providerId;
    private String providerName;
    private String providerAvatar;
    private Long categoryId;
    private String categoryName;
    private String title;
    private String description;
    private String coverImage;
    private String images;
    private BigDecimal price;
    private String priceUnit;
    private String serviceArea;
    private String serviceType;
    private Integer duration;
    private BigDecimal ratingAvg;
    private Integer ratingCount;
    private Integer orderCount;
    private Integer status;
    private String rejectReason;
    private LocalDateTime createdTime;
    private Boolean isFavorited;
}
