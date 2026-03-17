package com.petplatform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 宠物档案实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pet_info")
public class Pet extends BaseEntity {

    private Long ownerId;
    private String name;
    private String species;
    private String breed;
    private Integer gender;
    private LocalDate birthDate;
    private BigDecimal weight;
    private String color;
    private String avatar;
    private String photos;
    private String healthStatus;
    private Integer isNeutered;
    private Integer isVaccinated;
    private String vaccineInfo;
    private String medicalHistory;
    private String characterTrait;
    private String description;
}
