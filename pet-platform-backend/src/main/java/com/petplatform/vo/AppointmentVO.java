package com.petplatform.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class AppointmentVO {
    private Long id;
    private Long userId;
    private String userName;
    private Long providerId;
    private String providerName;
    private Long serviceId;
    private String serviceTitle;
    private Long petId;
    private String petName;
    private Long orderId;
    private LocalDate appointmentDate;
    private String appointmentTime;
    private Integer status;
    private String statusText;
    private String remark;
    private String cancelReason;
    private LocalDateTime createdTime;
}
