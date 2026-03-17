package com.petplatform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.petplatform.dto.AppointmentDTO;
import com.petplatform.entity.Appointment;
import com.petplatform.vo.AppointmentVO;

/**
 * 预约服务接口
 */
public interface AppointmentInfoService extends IService<Appointment> {

    /**
     * 创建预约
     */
    void createAppointment(AppointmentDTO dto);

    /**
     * 确认预约
     */
    void confirmAppointment(Long id);

    /**
     * 取消预约
     */
    void cancelAppointment(Long id, String reason);

    /**
     * 完成预约
     */
    void completeAppointment(Long id);

    /**
     * 获取我的预约
     */
    IPage<AppointmentVO> getMyAppointments(Integer page, Integer size);

    /**
     * 获取服务商预约
     */
    IPage<AppointmentVO> getProviderAppointments(Integer page, Integer size);
}
