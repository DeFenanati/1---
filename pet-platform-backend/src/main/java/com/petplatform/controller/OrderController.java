package com.petplatform.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petplatform.common.result.Result;
import com.petplatform.dto.OrderCreateDTO;
import com.petplatform.service.OrderInfoService;
import com.petplatform.vo.OrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 订单控制器
 */
@Tag(name = "订单管理", description = "订单创建、支付、取消、完成")
@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderInfoService orderInfoService;

    @Operation(summary = "创建订单")
    @PostMapping("/create")
    public Result<OrderVO> createOrder(@Valid @RequestBody OrderCreateDTO dto) {
        return Result.success(orderInfoService.createOrder(dto));
    }

    @Operation(summary = "支付订单")
    @PostMapping("/{id}/pay")
    public Result<Void> payOrder(@PathVariable Long id, @RequestParam String payMethod) {
        orderInfoService.payOrder(id, payMethod);
        return Result.success();
    }

    @Operation(summary = "取消订单")
    @PostMapping("/{id}/cancel")
    public Result<Void> cancelOrder(@PathVariable Long id, @RequestParam(required = false) String reason) {
        orderInfoService.cancelOrder(id, reason);
        return Result.success();
    }

    @Operation(summary = "确认完成订单")
    @PostMapping("/{id}/complete")
    public Result<Void> completeOrder(@PathVariable Long id) {
        orderInfoService.completeOrder(id);
        return Result.success();
    }

    @Operation(summary = "接单")
    @PostMapping("/{id}/accept")
    public Result<Void> acceptOrder(@PathVariable Long id) {
        orderInfoService.acceptOrder(id);
        return Result.success();
    }

    @Operation(summary = "获取订单详情")
    @GetMapping("/{id}")
    public Result<OrderVO> getOrderDetail(@PathVariable Long id) {
        return Result.success(orderInfoService.getOrderDetail(id));
    }

    @Operation(summary = "获取我的订单（买家）")
    @GetMapping("/my")
    public Result<IPage<OrderVO>> getMyOrders(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        return Result.success(orderInfoService.getMyOrders(page, size, status));
    }

    @Operation(summary = "获取服务商订单（卖家）")
    @GetMapping("/provider")
    public Result<IPage<OrderVO>> getProviderOrders(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        return Result.success(orderInfoService.getProviderOrders(page, size, status));
    }
}
