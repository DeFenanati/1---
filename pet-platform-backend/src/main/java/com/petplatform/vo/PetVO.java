package com.petplatform.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class PetVO {
    private Long id;
    private Long ownerId;
    private String ownerName;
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
    private LocalDateTime createdTime;
}
