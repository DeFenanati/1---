package com.petplatform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 预约实体
 */
@Data
@TableName("appointment")
public class Appointment implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long providerId;
    private Long serviceId;
    private Long petId;
    private Long orderId;
    private LocalDate appointmentDate;
    private String appointmentTime;
    private Integer status;
    private String remark;
    private String cancelReason;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}
