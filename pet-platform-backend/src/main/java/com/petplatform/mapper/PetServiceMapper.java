package com.petplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petplatform.entity.PetService;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PetServiceMapper extends BaseMapper<PetService> {
}
