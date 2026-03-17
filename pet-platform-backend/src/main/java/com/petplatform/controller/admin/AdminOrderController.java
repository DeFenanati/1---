package com.petplatform.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petplatform.common.result.Result;
import com.petplatform.entity.Order;
import com.petplatform.service.OrderInfoService;
import com.petplatform.vo.OrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理后台 - 订单管理控制器
 */
@Tag(name = "管理后台-订单管理", description = "订单列表")
@RestController
@RequestMapping("/api/admin/order")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderInfoService orderInfoService;

    @Operation(summary = "获取订单列表（管理后台）")
    @GetMapping("/list")
    public Result<IPage<OrderVO>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {

        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Order::getOrderNo, keyword);
        }
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreatedTime);

        IPage<Order> pageResult = orderInfoService.page(new Page<>(page, size), wrapper);
        IPage<OrderVO> voPage = pageResult.convert(order -> orderInfoService.getOrderDetail(order.getId()));
        return Result.success(voPage);
    }
}
