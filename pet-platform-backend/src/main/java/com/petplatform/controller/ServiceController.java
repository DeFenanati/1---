package com.petplatform.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petplatform.common.result.Result;
import com.petplatform.dto.ServiceDTO;
import com.petplatform.entity.ServiceCategory;
import com.petplatform.mapper.ServiceCategoryMapper;
import com.petplatform.service.PetServiceService;
import com.petplatform.vo.ServiceVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 宠物服务控制器
 */
@Tag(name = "宠物服务", description = "服务发布、搜索、管理")
@RestController
@RequestMapping("/api/service")
@RequiredArgsConstructor
public class ServiceController {

    private final PetServiceService petServiceService;
    private final ServiceCategoryMapper serviceCategoryMapper;

    @Operation(summary = "发布服务")
    @PostMapping
    public Result<Void> publishService(@Valid @RequestBody ServiceDTO dto) {
        petServiceService.publishService(dto);
        return Result.success();
    }

    @Operation(summary = "更新服务")
    @PutMapping("/{id}")
    public Result<Void> updateService(@PathVariable Long id, @Valid @RequestBody ServiceDTO dto) {
        petServiceService.updateService(id, dto);
        return Result.success();
    }

    @Operation(summary = "删除服务")
    @DeleteMapping("/{id}")
    public Result<Void> deleteService(@PathVariable Long id) {
        petServiceService.deleteService(id);
        return Result.success();
    }

    @Operation(summary = "获取服务详情")
    @GetMapping("/{id}")
    public Result<ServiceVO> getServiceDetail(@PathVariable Long id) {
        return Result.success(petServiceService.getServiceDetail(id));
    }

    @Operation(summary = "获取服务列表")
    @GetMapping("/list")
    public Result<IPage<ServiceVO>> getServiceList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String serviceType,
            @RequestParam(required = false) String minPrice,
            @RequestParam(required = false) String maxPrice,
            @RequestParam(required = false) String sortBy) {
        return Result.success(petServiceService.getServiceList(page, size, keyword, categoryId, serviceType, minPrice, maxPrice, sortBy));
    }

    @Operation(summary = "获取我发布的服务")
    @GetMapping("/my")
    public Result<IPage<ServiceVO>> getMyServices(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(petServiceService.getMyServices(page, size));
    }

    @Operation(summary = "获取服务分类列表")
    @GetMapping("/categories")
    public Result<List<ServiceCategory>> getCategories() {
        List<ServiceCategory> categories = serviceCategoryMapper.selectList(
                new LambdaQueryWrapper<ServiceCategory>()
                        .eq(ServiceCategory::getType, "service")
                        .eq(ServiceCategory::getStatus, 1)
                        .orderByAsc(ServiceCategory::getSortOrder)
        );
        return Result.success(categories);
    }
}
