package com.petplatform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 领养申请实体
 */
@Data
@TableName("adoption_application")
public class AdoptionApplication implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long adoptionId;
    private Long applicantId;
    private String realName;
    private String phone;
    private String reason;
    private String experience;
    private String livingCondition;
    private Integer status;
    private String rejectReason;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}
