package com.petplatform.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petplatform.common.result.Result;
import com.petplatform.dto.AuditDTO;
import com.petplatform.entity.Product;
import com.petplatform.service.ProductInfoService;
import com.petplatform.vo.ProductVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理后台 - 商品管理控制器
 */
@Tag(name = "管理后台-商品管理", description = "商品列表、审核")
@RestController
@RequestMapping("/api/admin/product")
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductInfoService productInfoService;

    @Operation(summary = "获取商品列表（管理后台）")
    @GetMapping("/list")
    public Result<IPage<ProductVO>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {

        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Product::getName, keyword);
        }
        if (status != null) {
            wrapper.eq(Product::getStatus, status);
        }
        wrapper.orderByDesc(Product::getCreatedTime);

        IPage<Product> pageResult = productInfoService.page(new Page<>(page, size), wrapper);
        IPage<ProductVO> voPage = pageResult.convert(product -> productInfoService.getProductDetail(product.getId()));
        return Result.success(voPage);
    }

    @Operation(summary = "审核商品")
    @PutMapping("/{id}/audit")
    public Result<Void> audit(@PathVariable Long id, @Valid @RequestBody AuditDTO dto) {
        Product product = productInfoService.getById(id);
        if (product == null) {
            return Result.error("商品不存在");
        }
        product.setStatus(dto.getStatus());
        if (dto.getRejectReason() != null) {
            product.setRejectReason(dto.getRejectReason());
        }
        productInfoService.updateById(product);
        return Result.success();
    }
}
