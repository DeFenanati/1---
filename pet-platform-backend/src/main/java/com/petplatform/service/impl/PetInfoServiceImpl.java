package com.petplatform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petplatform.common.exception.BusinessException;
import com.petplatform.dto.PetDTO;
import com.petplatform.entity.Pet;
import com.petplatform.entity.User;
import com.petplatform.mapper.PetMapper;
import com.petplatform.mapper.UserMapper;
import com.petplatform.security.SecurityUtils;
import com.petplatform.service.PetInfoService;
import com.petplatform.vo.PetVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 宠物档案服务实现类
 */
@Service
@RequiredArgsConstructor
public class PetInfoServiceImpl extends ServiceImpl<PetMapper, Pet> implements PetInfoService {

    private final UserMapper userMapper;

    @Override
    public void addPet(PetDTO dto) {
        Long userId = SecurityUtils.getUserId();
        Pet pet = new Pet();
        BeanUtils.copyProperties(dto, pet);
        pet.setOwnerId(userId);
        save(pet);
    }

    @Override
    public void updatePet(Long id, PetDTO dto) {
        Long userId = SecurityUtils.getUserId();
        Pet pet = getById(id);
        if (pet == null) {
            throw new BusinessException("宠物不存在");
        }
        if (!pet.getOwnerId().equals(userId)) {
            throw new BusinessException("无权操作他人的宠物");
        }
        BeanUtils.copyProperties(dto, pet);
        pet.setId(id);
        updateById(pet);
    }

    @Override
    public void deletePet(Long id) {
        Long userId = SecurityUtils.getUserId();
        Pet pet = getById(id);
        if (pet == null) {
            throw new BusinessException("宠物不存在");
        }
        if (!pet.getOwnerId().equals(userId)) {
            throw new BusinessException("无权操作他人的宠物");
        }
        removeById(id);
    }

    @Override
    public PetVO getPetDetail(Long id) {
        Pet pet = getById(id);
        if (pet == null) {
            throw new BusinessException("宠物不存在");
        }
        return convertToVO(pet);
    }

    @Override
    public List<PetVO> getMyPets() {
        Long userId = SecurityUtils.getUserId();
        List<Pet> pets = list(
                new LambdaQueryWrapper<Pet>()
                        .eq(Pet::getOwnerId, userId)
                        .orderByDesc(Pet::getCreatedTime)
        );
        return pets.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    private PetVO convertToVO(Pet pet) {
        PetVO vo = new PetVO();
        BeanUtils.copyProperties(pet, vo);
        // 查询主人信息
        User owner = userMapper.selectById(pet.getOwnerId());
        if (owner != null) {
            vo.setOwnerName(owner.getNickname());
        }
        return vo;
    }
}
