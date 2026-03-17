package com.petplatform.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AdoptionDTO {
    @NotBlank(message = "宠物名不能为空")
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
}
