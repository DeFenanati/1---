package com.petplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petplatform.entity.Review;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ReviewMapper extends BaseMapper<Review> {
}
