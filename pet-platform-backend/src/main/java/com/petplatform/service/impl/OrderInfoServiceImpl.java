package com.petplatform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petplatform.common.exception.BusinessException;
import com.petplatform.common.result.ResultCode;
import com.petplatform.dto.OrderCreateDTO;
import com.petplatform.entity.*;
import com.petplatform.mapper.*;
import com.petplatform.security.SecurityUtils;
import com.petplatform.service.OrderInfoService;
import com.petplatform.vo.OrderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * 订单服务实现类
 */
@Service
@RequiredArgsConstructor
public class OrderInfoServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderInfoService {

    private final OrderItemMapper orderItemMapper;
    private final UserMapper userMapper;
    private final PetServiceMapper petServiceMapper;
    private final ProductMapper productMapper;
    private final ReviewMapper reviewMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO createOrder(OrderCreateDTO dto) {
        Long userId = SecurityUtils.getUserId();

        // 生成订单号: ORD + yyyyMMddHHmmss + 4位随机数
        String orderNo = "ORD" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", new Random().nextInt(10000));

        // 计算总金额并创建订单项
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (OrderCreateDTO.OrderItemDTO itemDTO : dto.getItems()) {
            OrderItem item = new OrderItem();
            item.setItemType(itemDTO.getItemType());
            item.setItemId(itemDTO.getItemId());
            item.setQuantity(itemDTO.getQuantity() != null ? itemDTO.getQuantity() : 1);

            // 根据类型查询商品/服务信息
            if ("service".equals(itemDTO.getItemType())) {
                PetService petService = petServiceMapper.selectById(itemDTO.getItemId());
                if (petService == null) {
                    throw new BusinessException("服务不存在");
                }
                item.setItemName(petService.getTitle());
                item.setItemImage(petService.getCoverImage());
                item.setPrice(petService.getPrice());
                item.setSubtotal(petService.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            } else if ("product".equals(itemDTO.getItemType())) {
                Product product = productMapper.selectById(itemDTO.getItemId());
                if (product == null) {
                    throw new BusinessException("商品不存在");
                }
                if (product.getStock() < item.getQuantity()) {
                    throw new BusinessException(ResultCode.STOCK_NOT_ENOUGH);
                }
                item.setItemName(product.getName());
                item.setItemImage(product.getCoverImage());
                item.setPrice(product.getPrice());
                item.setSubtotal(product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));

                // 扣减库存
                product.setStock(product.getStock() - item.getQuantity());
                productMapper.updateById(product);
            }

            totalAmount = totalAmount.add(item.getSubtotal());
            orderItems.add(item);
        }

        // 创建订单
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setProviderId(dto.getProviderId());
        order.setOrderType(dto.getOrderType());
        order.setTotalAmount(totalAmount);
        order.setPayAmount(totalAmount);
        order.setStatus(0); // 待支付
        order.setRemark(dto.getRemark());
        order.setContactName(dto.getContactName());
        order.setContactPhone(dto.getContactPhone());
        order.setAddress(dto.getAddress());
        save(order);

        // 保存订单项
        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
            orderItemMapper.insert(item);
        }

        return getOrderDetail(order.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payOrder(Long id, String payMethod) {
        Order order = getById(id);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        if (!order.getUserId().equals(SecurityUtils.getUserId())) {
            throw new BusinessException("无权操作此订单");
        }
        if (order.getStatus() != 0) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }
        order.setStatus(1); // 已支付
        order.setPayTime(LocalDateTime.now());
        order.setPayMethod(payMethod);
        updateById(order);
    }

    @Override
    public void cancelOrder(Long id, String reason) {
        Long userId = SecurityUtils.getUserId();
        Order order = getById(id);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        if (!order.getUserId().equals(userId) && !order.getProviderId().equals(userId)) {
            throw new BusinessException("无权操作此订单");
        }
        if (order.getStatus() >= 3) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        // 如果是商品订单且已付款，恢复库存
        if (order.getStatus() >= 1) {
            List<OrderItem> items = orderItemMapper.selectList(
                    new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, id)
            );
            for (OrderItem item : items) {
                if ("product".equals(item.getItemType())) {
                    Product product = productMapper.selectById(item.getItemId());
                    if (product != null) {
                        product.setStock(product.getStock() + item.getQuantity());
                        productMapper.updateById(product);
                    }
                }
            }
        }

        order.setStatus(4); // 已取消
        order.setCancelReason(reason);
        updateById(order);
    }

    @Override
    public void completeOrder(Long id) {
        Long userId = SecurityUtils.getUserId();
        Order order = getById(id);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此订单");
        }
        if (order.getStatus() != 2) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }
        order.setStatus(3); // 已完成
        order.setCompleteTime(LocalDateTime.now());
        updateById(order);

        // 更新服务/商品的销量
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, id)
        );
        for (OrderItem item : items) {
            if ("service".equals(item.getItemType())) {
                PetService petService = petServiceMapper.selectById(item.getItemId());
                if (petService != null) {
                    petService.setOrderCount(petService.getOrderCount() + item.getQuantity());
                    petServiceMapper.updateById(petService);
                }
            } else if ("product".equals(item.getItemType())) {
                Product product = productMapper.selectById(item.getItemId());
                if (product != null) {
                    product.setSalesCount(product.getSalesCount() + item.getQuantity());
                    productMapper.updateById(product);
                }
            }
        }
    }

    @Override
    public void acceptOrder(Long id) {
        Long userId = SecurityUtils.getUserId();
        Order order = getById(id);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        if (!order.getProviderId().equals(userId)) {
            throw new BusinessException("无权操作此订单");
        }
        if (order.getStatus() != 1) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }
        order.setStatus(2); // 进行中
        updateById(order);
    }

    @Override
    public OrderVO getOrderDetail(Long id) {
        Order order = getById(id);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        return convertToVO(order);
    }

    @Override
    public IPage<OrderVO> getMyOrders(Integer page, Integer size, Integer status) {
        Long userId = SecurityUtils.getUserId();
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId);
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreatedTime);
        IPage<Order> pageResult = page(new Page<>(page, size), wrapper);
        return pageResult.convert(this::convertToVO);
    }

    @Override
    public IPage<OrderVO> getProviderOrders(Integer page, Integer size, Integer status) {
        Long userId = SecurityUtils.getUserId();
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getProviderId, userId);
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreatedTime);
        IPage<Order> pageResult = page(new Page<>(page, size), wrapper);
        return pageResult.convert(this::convertToVO);
    }

    private OrderVO convertToVO(Order order) {
        OrderVO vo = new OrderVO();
        BeanUtils.copyProperties(order, vo);

        // 状态文本
        switch (order.getStatus()) {
            case 0 -> vo.setStatusText("待支付");
            case 1 -> vo.setStatusText("已支付");
            case 2 -> vo.setStatusText("进行中");
            case 3 -> vo.setStatusText("已完成");
            case 4 -> vo.setStatusText("已取消");
            default -> vo.setStatusText("未知");
        }

        // 查询用户和服务商信息
        User user = userMapper.selectById(order.getUserId());
        if (user != null) {
            vo.setUserName(user.getNickname());
        }
        if (order.getProviderId() != null) {
            User provider = userMapper.selectById(order.getProviderId());
            if (provider != null) {
                vo.setProviderName(provider.getNickname());
            }
        }

        // 查询订单项
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())
        );
        List<OrderVO.OrderItemVO> itemVOs = items.stream().map(item -> {
            OrderVO.OrderItemVO itemVO = new OrderVO.OrderItemVO();
            BeanUtils.copyProperties(item, itemVO);
            return itemVO;
        }).collect(Collectors.toList());
        vo.setItems(itemVOs);

        // 判断是否已评价
        if (order.getStatus() == 3) {
            Long reviewCount = reviewMapper.selectCount(
                    new LambdaQueryWrapper<Review>()
                            .eq(Review::getOrderId, order.getId())
                            .eq(Review::getUserId, order.getUserId())
            );
            vo.setHasReview(reviewCount > 0);
        } else {
            vo.setHasReview(false);
        }

        return vo;
    }
}
