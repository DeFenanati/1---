package com.petplatform.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petplatform.common.result.Result;
import com.petplatform.dto.AuditDTO;
import com.petplatform.entity.PetService;
import com.petplatform.service.PetServiceService;
import com.petplatform.vo.ServiceVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理后台 - 服务管理控制器
 */
@Tag(name = "管理后台-服务管理", description = "服务列表、审核")
@RestController
@RequestMapping("/api/admin/service")
@RequiredArgsConstructor
public class AdminServiceController {

    private final PetServiceService petServiceService;

    @Operation(summary = "获取服务列表（管理后台）")
    @GetMapping("/list")
    public Result<IPage<ServiceVO>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {

        LambdaQueryWrapper<PetService> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(PetService::getTitle, keyword);
        }
        if (status != null) {
            wrapper.eq(PetService::getStatus, status);
        }
        wrapper.orderByDesc(PetService::getCreatedTime);

        IPage<PetService> pageResult = petServiceService.page(new Page<>(page, size), wrapper);
        IPage<ServiceVO> voPage = pageResult.convert(service -> petServiceService.getServiceDetail(service.getId()));
        return Result.success(voPage);
    }

    @Operation(summary = "审核服务")
    @PutMapping("/{id}/audit")
    public Result<Void> audit(@PathVariable Long id, @Valid @RequestBody AuditDTO dto) {
        PetService service = petServiceService.getById(id);
        if (service == null) {
            return Result.error("服务不存在");
        }
        service.setStatus(dto.getStatus());
        if (dto.getRejectReason() != null) {
            service.setRejectReason(dto.getRejectReason());
        }
        petServiceService.updateById(service);
        return Result.success();
    }
}
