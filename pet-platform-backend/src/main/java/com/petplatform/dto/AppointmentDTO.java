package com.petplatform.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class AppointmentDTO {
    @NotNull(message = "服务ID不能为空")
    private Long serviceId;
    private Long petId;
    @NotNull(message = "预约日期不能为空")
    private LocalDate appointmentDate;
    @NotNull(message = "预约时段不能为空")
    private String appointmentTime;
    private String remark;
}
