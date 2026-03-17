package com.petplatform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 领养发布实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("adoption")
public class Adoption extends BaseEntity {

    private Long publisherId;
    private String petName;
    private String species;
    private String breed;
    private Integer gender;
    private String age;
    private String coverImage;
    private String images;
    private String healthDesc;
    private Integer isNeutered;
    private Integer isVaccinated;
    private String description;
    private String requirement;
    private String contactInfo;
    private String address;
    private Integer status;
}
