package com.petplatform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petplatform.common.exception.BusinessException;
import com.petplatform.dto.ServiceDTO;
import com.petplatform.entity.PetService;
import com.petplatform.entity.ServiceCategory;
import com.petplatform.entity.User;
import com.petplatform.entity.UserFavorite;
import com.petplatform.mapper.PetServiceMapper;
import com.petplatform.mapper.ServiceCategoryMapper;
import com.petplatform.mapper.UserFavoriteMapper;
import com.petplatform.mapper.UserMapper;
import com.petplatform.security.SecurityUtils;
import com.petplatform.service.PetServiceService;
import com.petplatform.vo.ServiceVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 宠物服务业务实现类
 */
@Service
@RequiredArgsConstructor
public class PetServiceServiceImpl extends ServiceImpl<PetServiceMapper, PetService> implements PetServiceService {

    private final UserMapper userMapper;
    private final ServiceCategoryMapper serviceCategoryMapper;
    private final UserFavoriteMapper userFavoriteMapper;

    @Override
    public void publishService(ServiceDTO dto) {
        Long userId = SecurityUtils.getUserId();
        PetService service = new PetService();
        BeanUtils.copyProperties(dto, service);
        service.setProviderId(userId);
        service.setStatus(0); // 待审核
        service.setRatingAvg(BigDecimal.ZERO);
        service.setRatingCount(0);
        service.setOrderCount(0);
        save(service);
    }

    @Override
    public void updateService(Long id, ServiceDTO dto) {
        Long userId = SecurityUtils.getUserId();
        PetService service = getById(id);
        if (service == null) {
            throw new BusinessException("服务不存在");
        }
        if (!service.getProviderId().equals(userId)) {
            throw new BusinessException("无权操作他人的服务");
        }
        BeanUtils.copyProperties(dto, service);
        service.setId(id);
        service.setStatus(0); // 修改后重新审核
        updateById(service);
    }

    @Override
    public void deleteService(Long id) {
        Long userId = SecurityUtils.getUserId();
        PetService service = getById(id);
        if (service == null) {
            throw new BusinessException("服务不存在");
        }
        if (!service.getProviderId().equals(userId)) {
            throw new BusinessException("无权操作他人的服务");
        }
        removeById(id);
    }

    @Override
    public ServiceVO getServiceDetail(Long id) {
        PetService service = getById(id);
        if (service == null) {
            throw new BusinessException("服务不存在");
        }
        return convertToVO(service);
    }

    @Override
    public IPage<ServiceVO> getServiceList(Integer page, Integer size, String keyword,
                                            Long categoryId, String serviceType,
                                            String minPrice, String maxPrice, String sortBy) {
        LambdaQueryWrapper<PetService> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PetService::getStatus, 1); // 只查已上架

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(PetService::getTitle, keyword)
                    .or().like(PetService::getDescription, keyword));
        }
        if (categoryId != null) {
            wrapper.eq(PetService::getCategoryId, categoryId);
        }
        if (serviceType != null && !serviceType.isEmpty()) {
            wrapper.eq(PetService::getServiceType, serviceType);
        }
        if (minPrice != null && !minPrice.isEmpty()) {
            wrapper.ge(PetService::getPrice, new BigDecimal(minPrice));
        }
        if (maxPrice != null && !maxPrice.isEmpty()) {
            wrapper.le(PetService::getPrice, new BigDecimal(maxPrice));
        }

        // 排序
        if ("price_asc".equals(sortBy)) {
            wrapper.orderByAsc(PetService::getPrice);
        } else if ("price_desc".equals(sortBy)) {
            wrapper.orderByDesc(PetService::getPrice);
        } else if ("rating".equals(sortBy)) {
            wrapper.orderByDesc(PetService::getRatingAvg);
        } else if ("sales".equals(sortBy)) {
            wrapper.orderByDesc(PetService::getOrderCount);
        } else {
            wrapper.orderByDesc(PetService::getCreatedTime);
        }

        IPage<PetService> pageResult = page(new Page<>(page, size), wrapper);
        return pageResult.convert(this::convertToVO);
    }

    @Override
    public IPage<ServiceVO> getMyServices(Integer page, Integer size) {
        Long userId = SecurityUtils.getUserId();
        LambdaQueryWrapper<PetService> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PetService::getProviderId, userId)
                .orderByDesc(PetService::getCreatedTime);
        IPage<PetService> pageResult = page(new Page<>(page, size), wrapper);
        return pageResult.convert(this::convertToVO);
    }

    private ServiceVO convertToVO(PetService service) {
        ServiceVO vo = new ServiceVO();
        BeanUtils.copyProperties(service, vo);

        // 查询服务商信息
        User provider = userMapper.selectById(service.getProviderId());
        if (provider != null) {
            vo.setProviderName(provider.getNickname());
            vo.setProviderAvatar(provider.getAvatar());
        }

        // 查询分类信息
        if (service.getCategoryId() != null) {
            ServiceCategory category = serviceCategoryMapper.selectById(service.getCategoryId());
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
                            .eq(UserFavorite::getTargetType, "service")
                            .eq(UserFavorite::getTargetId, service.getId())
            );
            vo.setIsFavorited(favCount > 0);
        } else {
            vo.setIsFavorited(false);
        }

        return vo;
    }
}
