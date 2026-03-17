package com.petplatform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.petplatform.dto.ReviewDTO;
import com.petplatform.entity.Review;
import com.petplatform.vo.ReviewVO;

/**
 * 评价服务接口
 */
public interface ReviewInfoService extends IService<Review> {

    /**
     * 添加评价
     */
    void addReview(ReviewDTO dto);

    /**
     * 获取目标评价列表
     */
    IPage<ReviewVO> getTargetReviews(String targetType, Long targetId, Integer page, Integer size);

    /**
     * 回复评价
     */
    void replyReview(Long id, String reply);
}
