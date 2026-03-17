package com.petplatform.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdoptionVO {
    private Long id;
    private Long publisherId;
    private String publisherName;
    private String publisherAvatar;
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
    private Integer applicationCount;
    private LocalDateTime createdTime;
    private Boolean isFavorited;
}
