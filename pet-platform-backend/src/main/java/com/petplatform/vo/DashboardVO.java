package com.petplatform.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class DashboardVO {
    private Long totalUsers;
    private Long totalOrders;
    private BigDecimal totalRevenue;
    private Long totalServices;
    private Long totalProducts;
    private Long totalAdoptions;
    private Long totalPosts;
    private Long pendingServiceAudits;
    private Long pendingAdoptionAudits;
    private Long pendingProductAudits;
    private List<Map<String, Object>> recentOrders;
    private List<Map<String, Object>> orderTrend;
    private List<Map<String, Object>> userRoleDistribution;
}
