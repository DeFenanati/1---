package com.petplatform.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petplatform.common.result.Result;
import com.petplatform.dto.AdoptionApplyDTO;
import com.petplatform.dto.AdoptionDTO;
import com.petplatform.entity.AdoptionApplication;
import com.petplatform.mapper.AdoptionApplicationMapper;
import com.petplatform.service.AdoptionInfoService;
import com.petplatform.vo.AdoptionVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 领养控制器
 */
@Tag(name = "领养管理", description = "领养发布、申请、审批")
@RestController
@RequestMapping("/api/adoption")
@RequiredArgsConstructor
public class AdoptionController {

    private final AdoptionInfoService adoptionInfoService;
    private final AdoptionApplicationMapper adoptionApplicationMapper;

    @Operation(summary = "发布领养信息")
    @PostMapping
    public Result<Void> publishAdoption(@Valid @RequestBody AdoptionDTO dto) {
        adoptionInfoService.publishAdoption(dto);
        return Result.success();
    }

    @Operation(summary = "更新领养信息")
    @PutMapping("/{id}")
    public Result<Void> updateAdoption(@PathVariable Long id, @Valid @RequestBody AdoptionDTO dto) {
        adoptionInfoService.updateAdoption(id, dto);
        return Result.success();
    }

    @Operation(summary = "获取领养详情")
    @GetMapping("/{id}")
    public Result<AdoptionVO> getAdoptionDetail(@PathVariable Long id) {
        return Result.success(adoptionInfoService.getAdoptionDetail(id));
    }

    @Operation(summary = "获取领养列表")
    @GetMapping("/list")
    public Result<IPage<AdoptionVO>> getAdoptionList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String species) {
        return Result.success(adoptionInfoService.getAdoptionList(page, size, keyword, species));
    }

    @Operation(summary = "获取我发布的领养")
    @GetMapping("/my")
    public Result<IPage<AdoptionVO>> getMyAdoptions(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(adoptionInfoService.getMyAdoptions(page, size));
    }

    @Operation(summary = "申请领养")
    @PostMapping("/{id}/apply")
    public Result<Void> applyAdoption(@PathVariable Long id, @Valid @RequestBody AdoptionApplyDTO dto) {
        adoptionInfoService.applyAdoption(id, dto);
        return Result.success();
    }

    @Operation(summary = "获取领养申请列表")
    @GetMapping("/{id}/applications")
    public Result<List<AdoptionApplication>> getApplications(@PathVariable Long id) {
        List<AdoptionApplication> applications = adoptionApplicationMapper.selectList(
                new LambdaQueryWrapper<AdoptionApplication>()
                        .eq(AdoptionApplication::getAdoptionId, id)
                        .orderByDesc(AdoptionApplication::getCreatedTime)
        );
        return Result.success(applications);
    }

    @Operation(summary = "通过领养申请")
    @PostMapping("/application/{id}/approve")
    public Result<Void> approveApplication(@PathVariable Long id) {
        adoptionInfoService.approveApplication(id);
        return Result.success();
    }

    @Operation(summary = "拒绝领养申请")
    @PostMapping("/application/{id}/reject")
    public Result<Void> rejectApplication(@PathVariable Long id, @RequestParam(required = false) String reason) {
        adoptionInfoService.rejectApplication(id, reason);
        return Result.success();
    }
}
