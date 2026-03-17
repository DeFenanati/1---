package com.petplatform.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderVO {
    private Long id;
    private String orderNo;
    private Long userId;
    private String userName;
    private Long providerId;
    private String providerName;
    private String orderType;
    private BigDecimal totalAmount;
    private BigDecimal payAmount;
    private Integer status;
    private String statusText;
    private LocalDateTime payTime;
    private String payMethod;
    private String remark;
    private String contactName;
    private String contactPhone;
    private String address;
    private String cancelReason;
    private LocalDateTime completeTime;
    private LocalDateTime createdTime;
    private List<OrderItemVO> items;
    private Boolean hasReview;

    @Data
    public static class OrderItemVO {
        private Long id;
        private String itemType;
        private Long itemId;
        private String itemName;
        private String itemImage;
        private BigDecimal price;
        private Integer quantity;
        private BigDecimal subtotal;
    }
}
