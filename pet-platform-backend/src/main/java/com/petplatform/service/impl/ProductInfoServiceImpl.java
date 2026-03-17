package com.petplatform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petplatform.common.exception.BusinessException;
import com.petplatform.dto.ProductDTO;
import com.petplatform.entity.Product;
import com.petplatform.entity.ServiceCategory;
import com.petplatform.entity.User;
import com.petplatform.entity.UserFavorite;
import com.petplatform.mapper.ProductMapper;
import com.petplatform.mapper.ServiceCategoryMapper;
import com.petplatform.mapper.UserFavoriteMapper;
import com.petplatform.mapper.UserMapper;
import com.petplatform.security.SecurityUtils;
import com.petplatform.service.ProductInfoService;
import com.petplatform.vo.ProductVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 商品服务实现类
 */
@Service
@RequiredArgsConstructor
public class ProductInfoServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductInfoService {

    private final UserMapper userMapper;
    private final ServiceCategoryMapper serviceCategoryMapper;
    private final UserFavoriteMapper userFavoriteMapper;

    @Override
    public void publishProduct(ProductDTO dto) {
        Long userId = SecurityUtils.getUserId();
        Product product = new Product();
        BeanUtils.copyProperties(dto, product);
        product.setProviderId(userId);
        product.setStatus(0); // 待审核
        product.setSalesCount(0);
        product.setRatingAvg(BigDecimal.ZERO);
        product.setRatingCount(0);
        save(product);
    }

    @Override
    public void updateProduct(Long id, ProductDTO dto) {
        Long userId = SecurityUtils.getUserId();
        Product product = getById(id);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        if (!product.getProviderId().equals(userId)) {
            throw new BusinessException("无权操作他人的商品");
        }
        BeanUtils.copyProperties(dto, product);
        product.setId(id);
        product.setStatus(0); // 修改后重新审核
        updateById(product);
    }

    @Override
    public void deleteProduct(Long id) {
        Long userId = SecurityUtils.getUserId();
        Product product = getById(id);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        if (!product.getProviderId().equals(userId)) {
            throw new BusinessException("无权操作他人的商品");
        }
        removeById(id);
    }

    @Override
    public ProductVO getProductDetail(Long id) {
        Product product = getById(id);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        return convertToVO(product);
    }

    @Override
    public IPage<ProductVO> getProductList(Integer page, Integer size, String keyword,
                                            Long categoryId, String minPrice,
                                            String maxPrice, String sortBy) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1); // 已上架

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Product::getName, keyword)
                    .or().like(Product::getDescription, keyword));
        }
        if (categoryId != null) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }
        if (minPrice != null && !minPrice.isEmpty()) {
            wrapper.ge(Product::getPrice, new BigDecimal(minPrice));
        }
        if (maxPrice != null && !maxPrice.isEmpty()) {
            wrapper.le(Product::getPrice, new BigDecimal(maxPrice));
        }

        // 排序
        if ("price_asc".equals(sortBy)) {
            wrapper.orderByAsc(Product::getPrice);
        } else if ("price_desc".equals(sortBy)) {
            wrapper.orderByDesc(Product::getPrice);
        } else if ("rating".equals(sortBy)) {
            wrapper.orderByDesc(Product::getRatingAvg);
        } else if ("sales".equals(sortBy)) {
            wrapper.orderByDesc(Product::getSalesCount);
        } else {
            wrapper.orderByDesc(Product::getCreatedTime);
        }

        IPage<Product> pageResult = page(new Page<>(page, size), wrapper);
        return pageResult.convert(this::convertToVO);
    }

    @Override
    public IPage<ProductVO> getMyProducts(Integer page, Integer size) {
        Long userId = SecurityUtils.getUserId();
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getProviderId, userId)
                .orderByDesc(Product::getCreatedTime);
        IPage<Product> pageResult = page(new Page<>(page, size), wrapper);
        return pageResult.convert(this::convertToVO);
    }

    private ProductVO convertToVO(Product product) {
        ProductVO vo = new ProductVO();
        BeanUtils.copyProperties(product, vo);

        // 查询商家信息
        User provider = userMapper.selectById(product.getProviderId());
        if (provider != null) {
            vo.setProviderName(provider.getNickname());
        }

        // 查询分类信息
        if (product.getCategoryId() != null) {
            ServiceCategory category = serviceCategoryMapper.selectById(product.getCategoryId());
            if (category != null) {
                vo.setCategoryName(category.getName());
            }
        }

        // 查询当前用户是否收藏
        Long currentUserId = SecurityUtils.getUserId();
        if (currentUserId != null) {
            Long favCount = userFavoriteMapper.selectCount(
                    new LambdaQueryWrapper<UserFavorite>()
                            .eq(UserFavorite::getUserId, currentUserId)
                            .eq(UserFavorite::getTargetType, "product")
                            .eq(UserFavorite::getTargetId, product.getId())
            );
            vo.setIsFavorited(favCount > 0);
        } else {
            vo.setIsFavorited(false);
        }

        return vo;
    }
}
