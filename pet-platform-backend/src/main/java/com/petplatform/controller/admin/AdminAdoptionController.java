package com.petplatform.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petplatform.common.result.Result;
import com.petplatform.dto.AuditDTO;
import com.petplatform.entity.Adoption;
import com.petplatform.service.AdoptionInfoService;
import com.petplatform.vo.AdoptionVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理后台 - 领养管理控制器
 */
@Tag(name = "管理后台-领养管理", description = "领养列表、审核")
@RestController
@RequestMapping("/api/admin/adoption")
@RequiredArgsConstructor
public class AdminAdoptionController {

    private final AdoptionInfoService adoptionInfoService;

    @Operation(summary = "获取领养列表（管理后台）")
    @GetMapping("/list")
    public Result<IPage<AdoptionVO>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {

        LambdaQueryWrapper<Adoption> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Adoption::getPetName, keyword);
        }
        if (status != null) {
            wrapper.eq(Adoption::getStatus, status);
        }
        wrapper.orderByDesc(Adoption::getCreatedTime);

        IPage<Adoption> pageResult = adoptionInfoService.page(new Page<>(page, size), wrapper);
        IPage<AdoptionVO> voPage = pageResult.convert(adoption -> adoptionInfoService.getAdoptionDetail(adoption.getId()));
        return Result.success(voPage);
    }

    @Operation(summary = "审核领养信息")
    @PutMapping("/{id}/audit")
    public Result<Void> audit(@PathVariable Long id, @Valid @RequestBody AuditDTO dto) {
        Adoption adoption = adoptionInfoService.getById(id);
        if (adoption == null) {
            return Result.error("领养信息不存在");
        }
        adoption.setStatus(dto.getStatus());
        adoptionInfoService.updateById(adoption);
        return Result.success();
    }
}
