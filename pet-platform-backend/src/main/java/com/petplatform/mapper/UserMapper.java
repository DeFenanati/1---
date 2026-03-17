package com.petplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petplatform.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
