package com.petplatform.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petplatform.common.exception.BusinessException;
import com.petplatform.common.result.Result;
import com.petplatform.dto.ReviewDTO;
import com.petplatform.entity.Review;
import com.petplatform.security.SecurityUtils;
import com.petplatform.service.ReviewInfoService;
import com.petplatform.vo.ReviewVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 评价控制器
 */
@Tag(name = "评价管理", description = "评价发布、查询、回复")
@RestController
@RequestMapping("/api/review")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewInfoService reviewInfoService;

    @Operation(summary = "添加评价")
    @PostMapping
    public Result<Void> addReview(@Valid @RequestBody ReviewDTO dto) {
        reviewInfoService.addReview(dto);
        return Result.success();
    }

    @Operation(summary = "获取目标评价列表")
    @GetMapping("/target")
    public Result<IPage<ReviewVO>> getTargetReviews(
            @RequestParam String targetType,
            @RequestParam Long targetId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(reviewInfoService.getTargetReviews(targetType, targetId, page, size));
    }

    @Operation(summary = "获取评价列表")
    @GetMapping("/list")
    public Result<IPage<ReviewVO>> getReviewList(
            @RequestParam(required = false) String targetType,
            @RequestParam(required = false) Long targetId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(reviewInfoService.getTargetReviews(
                targetType != null ? targetType : "product",
                targetId != null ? targetId : 0L,
                page, size));
    }

    @Operation(summary = "获取我的评价")
    @GetMapping("/my")
    public Result<IPage<ReviewVO>> getMyReviews(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long userId = SecurityUtils.getUserId();
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getUserId, userId)
                .orderByDesc(Review::getCreatedTime);
        IPage<Review> pageResult = reviewInfoService.page(new Page<>(page, size), wrapper);
        return Result.success(pageResult.convert(review -> {
            ReviewVO vo = new ReviewVO();
            org.springframework.beans.BeanUtils.copyProperties(review, vo);
            return vo;
        }));
    }

    @Operation(summary = "删除评价")
    @DeleteMapping("/{id}")
    public Result<Void> deleteReview(@PathVariable Long id) {
        Long userId = SecurityUtils.getUserId();
        Review review = reviewInfoService.getById(id);
        if (review == null) {
            throw new BusinessException("评价不存在");
        }
        if (!review.getUserId().equals(userId) && !SecurityUtils.isAdmin()) {
            throw new BusinessException("无权删除此评价");
        }
        reviewInfoService.removeById(id);
        return Result.success();
    }

    @Operation(summary = "回复评价")
    @PostMapping("/{id}/reply")
    public Result<Void> replyReview(@PathVariable Long id, @RequestParam String reply) {
        reviewInfoService.replyReview(id, reply);
        return Result.success();
    }
}
