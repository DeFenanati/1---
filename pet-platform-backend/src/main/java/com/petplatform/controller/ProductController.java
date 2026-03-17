package com.petplatform.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petplatform.common.result.Result;
import com.petplatform.dto.ProductDTO;
import com.petplatform.service.ProductInfoService;
import com.petplatform.vo.ProductVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petplatform.entity.ServiceCategory;
import com.petplatform.mapper.ServiceCategoryMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品控制器
 */
@Tag(name = "商品管理", description = "商品发布、搜索、管理")
@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductInfoService productInfoService;
    private final ServiceCategoryMapper serviceCategoryMapper;

    @Operation(summary = "获取商品分类列表")
    @GetMapping("/categories")
    public Result<List<ServiceCategory>> getCategories() {
        List<ServiceCategory> categories = serviceCategoryMapper.selectList(
                new LambdaQueryWrapper<ServiceCategory>()
                        .eq(ServiceCategory::getType, "product")
                        .eq(ServiceCategory::getStatus, 1)
                        .orderByAsc(ServiceCategory::getSortOrder)
        );
        return Result.success(categories);
    }

    @Operation(summary = "发布商品")
    @PostMapping
    public Result<Void> publishProduct(@Valid @RequestBody ProductDTO dto) {
        productInfoService.publishProduct(dto);
        return Result.success();
    }

    @Operation(summary = "更新商品")
    @PutMapping("/{id}")
    public Result<Void> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductDTO dto) {
        productInfoService.updateProduct(id, dto);
        return Result.success();
    }

    @Operation(summary = "删除商品")
    @DeleteMapping("/{id}")
    public Result<Void> deleteProduct(@PathVariable Long id) {
        productInfoService.deleteProduct(id);
        return Result.success();
    }

    @Operation(summary = "获取商品详情")
    @GetMapping("/{id}")
    public Result<ProductVO> getProductDetail(@PathVariable Long id) {
        return Result.success(productInfoService.getProductDetail(id));
    }

    @Operation(summary = "获取商品列表")
    @GetMapping("/list")
    public Result<IPage<ProductVO>> getProductList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String minPrice,
            @RequestParam(required = false) String maxPrice,
            @RequestParam(required = false) String sortBy) {
        return Result.success(productInfoService.getProductList(page, size, keyword, categoryId, minPrice, maxPrice, sortBy));
    }

    @Operation(summary = "获取我发布的商品")
    @GetMapping("/my")
    public Result<IPage<ProductVO>> getMyProducts(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(productInfoService.getMyProducts(page, size));
    }
}
