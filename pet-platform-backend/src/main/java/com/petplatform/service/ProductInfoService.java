package com.petplatform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.petplatform.dto.ProductDTO;
import com.petplatform.entity.Product;
import com.petplatform.vo.ProductVO;

/**
 * 商品服务接口
 */
public interface ProductInfoService extends IService<Product> {

    /**
     * 发布商品
     */
    void publishProduct(ProductDTO dto);

    /**
     * 更新商品
     */
    void updateProduct(Long id, ProductDTO dto);

    /**
     * 删除商品
     */
    void deleteProduct(Long id);

    /**
     * 获取商品详情
     */
    ProductVO getProductDetail(Long id);

    /**
     * 获取商品列表（分页搜索）
     */
    IPage<ProductVO> getProductList(Integer page, Integer size, String keyword,
                                     Long categoryId, String minPrice,
                                     String maxPrice, String sortBy);

    /**
     * 获取我发布的商品
     */
    IPage<ProductVO> getMyProducts(Integer page, Integer size);
}
