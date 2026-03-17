package com.petplatform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petplatform.common.exception.BusinessException;
import com.petplatform.dto.ReviewDTO;
import com.petplatform.entity.*;
import com.petplatform.mapper.*;
import com.petplatform.security.SecurityUtils;
import com.petplatform.service.ReviewInfoService;
import com.petplatform.vo.ReviewVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 评价服务实现类
 */
@Service
@RequiredArgsConstructor
public class ReviewInfoServiceImpl extends ServiceImpl<ReviewMapper, Review> implements ReviewInfoService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final UserMapper userMapper;
    private final PetServiceMapper petServiceMapper;
    private final ProductMapper productMapper;

    @Override
    public void addReview(ReviewDTO dto) {
        Long userId = SecurityUtils.getUserId();

        // 校验订单
        Order order = orderMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("无权评价此订单");
        }
        if (order.getStatus() != 3) {
            throw new BusinessException("订单未完成，无法评价");
        }

        // 检查是否已评价
        Long count = count(new LambdaQueryWrapper<Review>()
                .eq(Review::getOrderId, dto.getOrderId())
                .eq(Review::getUserId, userId));
        if (count > 0) {
            throw new BusinessException("该订单已评价");
        }

        // 获取订单项确定评价目标
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())
        );

        // 为每个订单项创建评价
        for (OrderItem item : items) {
            Review review = new Review();
            review.setUserId(userId);
            review.setOrderId(dto.getOrderId());
            review.setTargetType(item.getItemType());
            review.setTargetId(item.getItemId());
            review.setRating(dto.getRating());
            review.setContent(dto.getContent());
            review.setImages(dto.getImages());
            save(review);

            // 更新目标的评分
            updateTargetRating(item.getItemType(), item.getItemId());
        }
    }

    @Override
    public IPage<ReviewVO> getTargetReviews(String targetType, Long targetId, Integer page, Integer size) {
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getTargetType, targetType)
                .eq(Review::getTargetId, targetId)
                .orderByDesc(Review::getCreatedTime);

        IPage<Review> pageResult = page(new Page<>(page, size), wrapper);
        return pageResult.convert(this::convertToVO);
    }

    @Override
    public void replyReview(Long id, String reply) {
        Review review = getById(id);
        if (review == null) {
            throw new BusinessException("评价不存在");
        }

        // 校验权限：只有服务商/商家可以回复
        Long userId = SecurityUtils.getUserId();
        boolean hasPermission = false;

        if ("service".equals(review.getTargetType())) {
            PetService petService = petServiceMapper.selectById(review.getTargetId());
            if (petService != null && petService.getProviderId().equals(userId)) {
                hasPermission = true;
            }
        } else if ("product".equals(review.getTargetType())) {
            Product product = productMapper.selectById(review.getTargetId());
            if (product != null && product.getProviderId().equals(userId)) {
                hasPermission = true;
            }
        }

        // 管理员也可以回复
        if (SecurityUtils.isAdmin()) {
            hasPermission = true;
        }

        if (!hasPermission) {
            throw new BusinessException("无权回复此评价");
        }

        review.setReply(reply);
        review.setReplyTime(LocalDateTime.now());
        updateById(review);
    }

    /**
     * 更新评价目标的平均评分
     */
    private void updateTargetRating(String targetType, Long targetId) {
        List<Review> reviews = list(new LambdaQueryWrapper<Review>()
                .eq(Review::getTargetType, targetType)
                .eq(Review::getTargetId, targetId));

        if (reviews.isEmpty()) return;

        BigDecimal totalRating = reviews.stream()
                .map(r -> BigDecimal.valueOf(r.getRating()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal avgRating = totalRating.divide(BigDecimal.valueOf(reviews.size()), 1, RoundingMode.HALF_UP);
        int count = reviews.size();

        if ("service".equals(targetType)) {
            PetService petService = petServiceMapper.selectById(targetId);
            if (petService != null) {
                petService.setRatingAvg(avgRating);
                petService.setRatingCount(count);
                petServiceMapper.updateById(petService);
            }
        } else if ("product".equals(targetType)) {
            Product product = productMapper.selectById(targetId);
            if (product != null) {
                product.setRatingAvg(avgRating);
                product.setRatingCount(count);
                productMapper.updateById(product);
            }
        }
    }

    private ReviewVO convertToVO(Review review) {
        ReviewVO vo = new ReviewVO();
        BeanUtils.copyProperties(review, vo);

        // 查询评价用户信息
        User user = userMapper.selectById(review.getUserId());
        if (user != null) {
            vo.setUserName(user.getNickname());
            vo.setUserAvatar(user.getAvatar());
        }

        return vo;
    }
}
