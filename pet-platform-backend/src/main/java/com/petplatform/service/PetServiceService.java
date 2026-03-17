package com.petplatform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.petplatform.dto.ServiceDTO;
import com.petplatform.entity.PetService;
import com.petplatform.vo.ServiceVO;

/**
 * 宠物服务业务接口
 */
public interface PetServiceService extends IService<PetService> {

    /**
     * 发布服务
     */
    void publishService(ServiceDTO dto);

    /**
     * 更新服务
     */
    void updateService(Long id, ServiceDTO dto);

    /**
     * 删除服务
     */
    void deleteService(Long id);

    /**
     * 获取服务详情
     */
    ServiceVO getServiceDetail(Long id);

    /**
     * 获取服务列表（分页搜索）
     */
    IPage<ServiceVO> getServiceList(Integer page, Integer size, String keyword,
                                     Long categoryId, String serviceType,
                                     String minPrice, String maxPrice, String sortBy);

    /**
     * 获取我发布的服务
     */
    IPage<ServiceVO> getMyServices(Integer page, Integer size);
}
