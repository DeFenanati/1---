package com.petplatform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.petplatform.dto.PetDTO;
import com.petplatform.entity.Pet;
import com.petplatform.vo.PetVO;

import java.util.List;

/**
 * 宠物档案服务接口
 */
public interface PetInfoService extends IService<Pet> {

    /**
     * 添加宠物
     */
    void addPet(PetDTO dto);

    /**
     * 更新宠物信息
     */
    void updatePet(Long id, PetDTO dto);

    /**
     * 删除宠物
     */
    void deletePet(Long id);

    /**
     * 获取宠物详情
     */
    PetVO getPetDetail(Long id);

    /**
     * 获取我的宠物列表
     */
    List<PetVO> getMyPets();
}
