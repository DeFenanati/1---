package com.petplatform.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class OrderCreateDTO {
    @NotNull(message = "服务商ID不能为空")
    private Long providerId;
    private String orderType;
    private String contactName;
    private String contactPhone;
    private String address;
    private String remark;
    private List<OrderItemDTO> items;

    @Data
    public static class OrderItemDTO {
        private String itemType;
        private Long itemId;
        private Integer quantity;
    }
}
