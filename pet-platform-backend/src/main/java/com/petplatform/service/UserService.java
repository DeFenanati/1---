package com.petplatform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.petplatform.dto.PasswordUpdateDTO;
import com.petplatform.dto.UserUpdateDTO;
import com.petplatform.entity.User;
import com.petplatform.vo.UserVO;

/**
 * 用户服务接口
 */
public interface UserService extends IService<User> {

    /**
     * 获取当前用户资料
     */
    UserVO getProfile();

    /**
     * 更新个人资料
     */
    void updateProfile(UserUpdateDTO dto);

    /**
     * 修改密码
     */
    void updatePassword(PasswordUpdateDTO dto);

    /**
     * 获取用户公开信息
     */
    UserVO getUserPublicInfo(Long userId);
}
