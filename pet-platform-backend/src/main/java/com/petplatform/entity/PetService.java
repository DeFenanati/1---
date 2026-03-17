package com.petplatform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;

/**
 * 宠物服务实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pet_service")
public class PetService extends BaseEntity {

    private Long providerId;
    private Long categoryId;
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
}
