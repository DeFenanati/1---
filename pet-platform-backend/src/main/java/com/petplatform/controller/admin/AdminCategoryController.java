package com.petplatform.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petplatform.common.result.Result;
import com.petplatform.entity.ServiceCategory;
import com.petplatform.mapper.ServiceCategoryMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理后台 - 分类管理控制器
 */
@Tag(name = "管理后台-分类管理", description = "服务/商品分类CRUD")
@RestController
@RequestMapping("/api/admin/category")
@RequiredArgsConstructor
public class AdminCategoryController {

    private final ServiceCategoryMapper serviceCategoryMapper;

    @Operation(summary = "新增分类")
    @PostMapping
    public Result<Void> addCategory(@RequestBody ServiceCategory category) {
        category.setStatus(1);
        category.setCreatedTime(LocalDateTime.now());
        category.setUpdatedTime(LocalDateTime.now());
        serviceCategoryMapper.insert(category);
        return Result.success();
    }

    @Operation(summary = "更新分类")
    @PutMapping("/{id}")
    public Result<Void> updateCategory(@PathVariable Long id, @RequestBody ServiceCategory category) {
        ServiceCategory existing = serviceCategoryMapper.selectById(id);
        if (existing == null) {
            return Result.error("分类不存在");
        }
        category.setId(id);
        category.setUpdatedTime(LocalDateTime.now());
        serviceCategoryMapper.updateById(category);
        return Result.success();
    }

    @Operation(summary = "删除分类")
    @DeleteMapping("/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        ServiceCategory existing = serviceCategoryMapper.selectById(id);
        if (existing == null) {
            return Result.error("分类不存在");
        }
        serviceCategoryMapper.deleteById(id);
        return Result.success();
    }

    @Operation(summary = "获取分类列表")
    @GetMapping("/list")
    public Result<List<ServiceCategory>> list(
            @RequestParam(required = false) String type) {
        LambdaQueryWrapper<ServiceCategory> wrapper = new LambdaQueryWrapper<>();
        if (type != null && !type.isEmpty()) {
            wrapper.eq(ServiceCategory::getType, type);
        }
        wrapper.orderByAsc(ServiceCategory::getSortOrder);
        return Result.success(serviceCategoryMapper.selectList(wrapper));
    }
}
