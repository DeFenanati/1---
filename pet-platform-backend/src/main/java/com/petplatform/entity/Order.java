package com.petplatform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("order_info")
public class Order extends BaseEntity {

    private String orderNo;
    private Long userId;
    private Long providerId;
    private String orderType;
    private BigDecimal totalAmount;
    private BigDecimal payAmount;
    private Integer status;
    private LocalDateTime payTime;
    private String payMethod;
    private String remark;
    private String contactName;
    private String contactPhone;
    private String address;
    private String cancelReason;
    private LocalDateTime completeTime;
}
