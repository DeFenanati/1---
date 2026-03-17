package com.petplatform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petplatform.common.exception.BusinessException;
import com.petplatform.dto.AppointmentDTO;
import com.petplatform.entity.*;
import com.petplatform.mapper.*;
import com.petplatform.security.SecurityUtils;
import com.petplatform.service.AppointmentInfoService;
import com.petplatform.vo.AppointmentVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 预约服务实现类
 */
@Service
@RequiredArgsConstructor
public class AppointmentInfoServiceImpl extends ServiceImpl<AppointmentMapper, Appointment> implements AppointmentInfoService {

    private final PetServiceMapper petServiceMapper;
    private final PetMapper petMapper;
    private final UserMapper userMapper;

    @Override
    public void createAppointment(AppointmentDTO dto) {
        Long userId = SecurityUtils.getUserId();

        // 查询服务信息
        PetService petService = petServiceMapper.selectById(dto.getServiceId());
        if (petService == null) {
            throw new BusinessException("服务不存在");
        }

        Appointment appointment = new Appointment();
        appointment.setUserId(userId);
        appointment.setProviderId(petService.getProviderId());
        appointment.setServiceId(dto.getServiceId());
        appointment.setPetId(dto.getPetId());
        appointment.setAppointmentDate(dto.getAppointmentDate());
        appointment.setAppointmentTime(dto.getAppointmentTime());
        appointment.setRemark(dto.getRemark());
        appointment.setStatus(0); // 待确认
        appointment.setCreatedTime(LocalDateTime.now());
        appointment.setUpdatedTime(LocalDateTime.now());
        save(appointment);
    }

    @Override
    public void confirmAppointment(Long id) {
        Long userId = SecurityUtils.getUserId();
        Appointment appointment = getById(id);
        if (appointment == null) {
            throw new BusinessException("预约不存在");
        }
        if (!appointment.getProviderId().equals(userId)) {
            throw new BusinessException("无权操作此预约");
        }
        if (appointment.getStatus() != 0) {
            throw new BusinessException("预约状态异常");
        }
        appointment.setStatus(1); // 已确认
        appointment.setUpdatedTime(LocalDateTime.now());
        updateById(appointment);
    }

    @Override
    public void cancelAppointment(Long id, String reason) {
        Long userId = SecurityUtils.getUserId();
        Appointment appointment = getById(id);
        if (appointment == null) {
            throw new BusinessException("预约不存在");
        }
        if (!appointment.getUserId().equals(userId) && !appointment.getProviderId().equals(userId)) {
            throw new BusinessException("无权操作此预约");
        }
        if (appointment.getStatus() >= 2) {
            throw new BusinessException("预约状态异常");
        }
        appointment.setStatus(3); // 已取消
        appointment.setCancelReason(reason);
        appointment.setUpdatedTime(LocalDateTime.now());
        updateById(appointment);
    }

    @Override
    public void completeAppointment(Long id) {
        Long userId = SecurityUtils.getUserId();
        Appointment appointment = getById(id);
        if (appointment == null) {
            throw new BusinessException("预约不存在");
        }
        if (!appointment.getProviderId().equals(userId)) {
            throw new BusinessException("无权操作此预约");
        }
        if (appointment.getStatus() != 1) {
            throw new BusinessException("预约状态异常");
        }
        appointment.setStatus(2); // 已完成
        appointment.setUpdatedTime(LocalDateTime.now());
        updateById(appointment);
    }

    @Override
    public IPage<AppointmentVO> getMyAppointments(Integer page, Integer size) {
        Long userId = SecurityUtils.getUserId();
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Appointment::getUserId, userId)
                .orderByDesc(Appointment::getCreatedTime);
        IPage<Appointment> pageResult = page(new Page<>(page, size), wrapper);
        return pageResult.convert(this::convertToVO);
    }

    @Override
    public IPage<AppointmentVO> getProviderAppointments(Integer page, Integer size) {
        Long userId = SecurityUtils.getUserId();
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Appointment::getProviderId, userId)
                .orderByDesc(Appointment::getCreatedTime);
        IPage<Appointment> pageResult = page(new Page<>(page, size), wrapper);
        return pageResult.convert(this::convertToVO);
    }

    private AppointmentVO convertToVO(Appointment appointment) {
        AppointmentVO vo = new AppointmentVO();
        BeanUtils.copyProperties(appointment, vo);

        // 状态文本
        switch (appointment.getStatus()) {
            case 0 -> vo.setStatusText("待确认");
            case 1 -> vo.setStatusText("已确认");
            case 2 -> vo.setStatusText("已完成");
            case 3 -> vo.setStatusText("已取消");
            default -> vo.setStatusText("未知");
        }

        // 查询服务名称
        if (appointment.getServiceId() != null) {
            PetService petService = petServiceMapper.selectById(appointment.getServiceId());
            if (petService != null) {
                vo.setServiceTitle(petService.getTitle());
            }
        }

        // 查询宠物名称
        if (appointment.getPetId() != null) {
            Pet pet = petMapper.selectById(appointment.getPetId());
            if (pet != null) {
                vo.setPetName(pet.getName());
            }
        }

        // 查询用户和服务商信息
        User user = userMapper.selectById(appointment.getUserId());
        if (user != null) {
            vo.setUserName(user.getNickname());
        }
        if (appointment.getProviderId() != null) {
            User provider = userMapper.selectById(appointment.getProviderId());
            if (provider != null) {
                vo.setProviderName(provider.getNickname());
            }
        }

        return vo;
    }
}
