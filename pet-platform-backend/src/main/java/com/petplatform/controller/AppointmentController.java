package com.petplatform.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petplatform.common.result.Result;
import com.petplatform.dto.AppointmentDTO;
import com.petplatform.service.AppointmentInfoService;
import com.petplatform.vo.AppointmentVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 预约控制器
 */
@Tag(name = "预约管理", description = "预约创建、确认、取消、完成")
@RestController
@RequestMapping("/api/appointment")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentInfoService appointmentInfoService;

    @Operation(summary = "创建预约")
    @PostMapping
    public Result<Void> createAppointment(@Valid @RequestBody AppointmentDTO dto) {
        appointmentInfoService.createAppointment(dto);
        return Result.success();
    }

    @Operation(summary = "确认预约")
    @PostMapping("/{id}/confirm")
    public Result<Void> confirmAppointment(@PathVariable Long id) {
        appointmentInfoService.confirmAppointment(id);
        return Result.success();
    }

    @Operation(summary = "取消预约")
    @PostMapping("/{id}/cancel")
    public Result<Void> cancelAppointment(@PathVariable Long id, @RequestParam(required = false) String reason) {
        appointmentInfoService.cancelAppointment(id, reason);
        return Result.success();
    }

    @Operation(summary = "完成预约")
    @PostMapping("/{id}/complete")
    public Result<Void> completeAppointment(@PathVariable Long id) {
        appointmentInfoService.completeAppointment(id);
        return Result.success();
    }

    @Operation(summary = "拒绝预约")
    @PostMapping("/{id}/reject")
    public Result<Void> rejectAppointment(@PathVariable Long id, @RequestParam(required = false) String reason) {
        appointmentInfoService.cancelAppointment(id, reason);
        return Result.success();
    }

    @Operation(summary = "获取我的预约")
    @GetMapping("/my")
    public Result<IPage<AppointmentVO>> getMyAppointments(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(appointmentInfoService.getMyAppointments(page, size));
    }

    @Operation(summary = "获取服务商预约")
    @GetMapping("/provider")
    public Result<IPage<AppointmentVO>> getProviderAppointments(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(appointmentInfoService.getProviderAppointments(page, size));
    }
}
