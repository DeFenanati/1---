package com.petplatform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.petplatform.dto.AdoptionApplyDTO;
import com.petplatform.dto.AdoptionDTO;
import com.petplatform.entity.Adoption;
import com.petplatform.vo.AdoptionVO;

/**
 * 领养服务接口
 */
public interface AdoptionInfoService extends IService<Adoption> {

    /**
     * 发布领养信息
     */
    void publishAdoption(AdoptionDTO dto);

    /**
     * 更新领养信息
     */
    void updateAdoption(Long id, AdoptionDTO dto);

    /**
     * 获取领养详情
     */
    AdoptionVO getAdoptionDetail(Long id);

    /**
     * 获取领养列表（分页搜索）
     */
    IPage<AdoptionVO> getAdoptionList(Integer page, Integer size, String keyword, String species);

    /**
     * 获取我发布的领养
     */
    IPage<AdoptionVO> getMyAdoptions(Integer page, Integer size);

    /**
     * 申请领养
     */
    void applyAdoption(Long adoptionId, AdoptionApplyDTO dto);

    /**
     * 通过领养申请
     */
    void approveApplication(Long applicationId);

    /**
     * 拒绝领养申请
     */
    void rejectApplication(Long applicationId, String reason);
}
