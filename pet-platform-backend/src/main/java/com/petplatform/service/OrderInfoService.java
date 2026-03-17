package com.petplatform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.petplatform.dto.OrderCreateDTO;
import com.petplatform.entity.Order;
import com.petplatform.vo.OrderVO;

/**
 * 订单服务接口
 */
public interface OrderInfoService extends IService<Order> {

    /**
     * 创建订单
     */
    OrderVO createOrder(OrderCreateDTO dto);

    /**
     * 支付订单
     */
    void payOrder(Long id, String payMethod);

    /**
     * 取消订单
     */
    void cancelOrder(Long id, String reason);

    /**
     * 完成订单
     */
    void completeOrder(Long id);

    /**
     * 接单
     */
    void acceptOrder(Long id);

    /**
     * 获取订单详情
     */
    OrderVO getOrderDetail(Long id);

    /**
     * 获取我的订单（买家）
     */
    IPage<OrderVO> getMyOrders(Integer page, Integer size, Integer status);

    /**
     * 获取服务商订单（卖家）
     */
    IPage<OrderVO> getProviderOrders(Integer page, Integer size, Integer status);
}
