package com.petplatform.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class PetDTO {
    @NotBlank(message = "宠物名不能为空")
    private String name;
    @NotBlank(message = "物种不能为空")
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
