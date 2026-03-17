package com.petplatform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petplatform.entity.*;
import com.petplatform.mapper.*;
import com.petplatform.service.DashboardService;
import com.petplatform.vo.DashboardVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

/**
 * 仪表盘服务实现类
 */
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final UserMapper userMapper;
    private final OrderMapper orderMapper;
    private final PetServiceMapper petServiceMapper;
    private final ProductMapper productMapper;
    private final AdoptionMapper adoptionMapper;
    private final CommunityPostMapper communityPostMapper;

    @Override
    public DashboardVO getDashboardData() {
        DashboardVO vo = new DashboardVO();

        // 统计总数
        vo.setTotalUsers(userMapper.selectCount(null));
        vo.setTotalOrders(orderMapper.selectCount(null));
        vo.setTotalServices(petServiceMapper.selectCount(null));
        vo.setTotalProducts(productMapper.selectCount(null));
        vo.setTotalAdoptions(adoptionMapper.selectCount(null));
        vo.setTotalPosts(communityPostMapper.selectCount(null));

        // 计算总收入（已完成订单的支付金额）
        List<Order> completedOrders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>().eq(Order::getStatus, 3)
        );
        BigDecimal totalRevenue = completedOrders.stream()
                .map(Order::getPayAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        vo.setTotalRevenue(totalRevenue);

        // 待审核数量
        Long pendingServices = petServiceMapper.selectCount(
                new LambdaQueryWrapper<PetService>().eq(PetService::getStatus, 0)
        );
        Long pendingAdoptions = adoptionMapper.selectCount(
                new LambdaQueryWrapper<Adoption>().eq(Adoption::getStatus, 0)
        );
        vo.setPendingServiceAudits(pendingServices);
        vo.setPendingAdoptionAudits(pendingAdoptions);

        Long pendingProducts = productMapper.selectCount(
                new LambdaQueryWrapper<Product>().eq(Product::getStatus, 0)
        );
        vo.setPendingProductAudits(pendingProducts);

        // 最近5条订单
        List<Order> recentOrders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .orderByDesc(Order::getCreatedTime)
                        .last("LIMIT 5")
        );
        List<Map<String, Object>> recentOrderList = new ArrayList<>();
        for (Order order : recentOrders) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", order.getId());
            map.put("orderNo", order.getOrderNo());
            map.put("totalAmount", order.getTotalAmount());
            map.put("status", order.getStatus());
            map.put("createdTime", order.getCreatedTime());
            // 查询用户名
            User user = userMapper.selectById(order.getUserId());
            map.put("userName", user != null ? user.getNickname() : "");
            recentOrderList.add(map);
        }
        vo.setRecentOrders(recentOrderList);

        // 订单趋势（最近7天每天的订单数）
        List<Map<String, Object>> orderTrend = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime startOfDay = date.atStartOfDay();
            LocalDateTime endOfDay = date.atTime(LocalTime.MAX);

            Long dayCount = orderMapper.selectCount(
                    new LambdaQueryWrapper<Order>()
                            .ge(Order::getCreatedTime, startOfDay)
                            .le(Order::getCreatedTime, endOfDay)
            );

            Map<String, Object> map = new LinkedHashMap<>();
            map.put("date", date.toString());
            map.put("count", dayCount);
            orderTrend.add(map);
        }
        vo.setOrderTrend(orderTrend);

        // 用户角色分布
        List<Map<String, Object>> roleDistribution = new ArrayList<>();
        String[] roles = {"pet_owner", "service_provider", "admin"};
        String[] roleNames = {"宠物主人", "服务商", "管理员"};
        for (int i = 0; i < roles.length; i++) {
            Long roleCount = userMapper.selectCount(
                    new LambdaQueryWrapper<User>().eq(User::getRole, roles[i])
            );
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("role", roles[i]);
            map.put("name", roleNames[i]);
            map.put("count", roleCount);
            roleDistribution.add(map);
        }
        vo.setUserRoleDistribution(roleDistribution);

        return vo;
    }
}
