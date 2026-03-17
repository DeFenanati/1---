package com.petplatform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petplatform.common.exception.BusinessException;
import com.petplatform.dto.AdoptionApplyDTO;
import com.petplatform.dto.AdoptionDTO;
import com.petplatform.entity.Adoption;
import com.petplatform.entity.AdoptionApplication;
import com.petplatform.entity.User;
import com.petplatform.entity.UserFavorite;
import com.petplatform.mapper.AdoptionApplicationMapper;
import com.petplatform.mapper.AdoptionMapper;
import com.petplatform.mapper.UserFavoriteMapper;
import com.petplatform.mapper.UserMapper;
import com.petplatform.security.SecurityUtils;
import com.petplatform.service.AdoptionInfoService;
import com.petplatform.vo.AdoptionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 领养服务实现类
 */
@Service
@RequiredArgsConstructor
public class AdoptionInfoServiceImpl extends ServiceImpl<AdoptionMapper, Adoption> implements AdoptionInfoService {

    private final AdoptionApplicationMapper adoptionApplicationMapper;
    private final UserMapper userMapper;
    private final UserFavoriteMapper userFavoriteMapper;

    @Override
    public void publishAdoption(AdoptionDTO dto) {
        Long userId = SecurityUtils.getUserId();
        Adoption adoption = new Adoption();
        BeanUtils.copyProperties(dto, adoption);
        adoption.setPublisherId(userId);
        adoption.setStatus(0); // 待审核
        save(adoption);
    }

    @Override
    public void updateAdoption(Long id, AdoptionDTO dto) {
        Long userId = SecurityUtils.getUserId();
        Adoption adoption = getById(id);
        if (adoption == null) {
            throw new BusinessException("领养信息不存在");
        }
        if (!adoption.getPublisherId().equals(userId)) {
            throw new BusinessException("无权操作他人的领养信息");
        }
        BeanUtils.copyProperties(dto, adoption);
        adoption.setId(id);
        adoption.setStatus(0); // 修改后重新审核
        updateById(adoption);
    }

    @Override
    public AdoptionVO getAdoptionDetail(Long id) {
        Adoption adoption = getById(id);
        if (adoption == null) {
            throw new BusinessException("领养信息不存在");
        }
        return convertToVO(adoption);
    }

    @Override
    public IPage<AdoptionVO> getAdoptionList(Integer page, Integer size, String keyword, String species) {
        LambdaQueryWrapper<Adoption> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Adoption::getStatus, 1); // 已上架

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Adoption::getPetName, keyword)
                    .or().like(Adoption::getDescription, keyword));
        }
        if (species != null && !species.isEmpty()) {
            wrapper.eq(Adoption::getSpecies, species);
        }
        wrapper.orderByDesc(Adoption::getCreatedTime);

        IPage<Adoption> pageResult = page(new Page<>(page, size), wrapper);
        return pageResult.convert(this::convertToVO);
    }

    @Override
    public IPage<AdoptionVO> getMyAdoptions(Integer page, Integer size) {
        Long userId = SecurityUtils.getUserId();
        LambdaQueryWrapper<Adoption> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Adoption::getPublisherId, userId)
                .orderByDesc(Adoption::getCreatedTime);
        IPage<Adoption> pageResult = page(new Page<>(page, size), wrapper);
        return pageResult.convert(this::convertToVO);
    }

    @Override
    public void applyAdoption(Long adoptionId, AdoptionApplyDTO dto) {
        Long userId = SecurityUtils.getUserId();
        Adoption adoption = getById(adoptionId);
        if (adoption == null) {
            throw new BusinessException("领养信息不存在");
        }
        if (adoption.getStatus() != 1) {
            throw new BusinessException("该领养信息未上架");
        }
        if (adoption.getPublisherId().equals(userId)) {
            throw new BusinessException("不能申请自己发布的领养");
        }

        // 检查是否已申请
        Long count = adoptionApplicationMapper.selectCount(
                new LambdaQueryWrapper<AdoptionApplication>()
                        .eq(AdoptionApplication::getAdoptionId, adoptionId)
                        .eq(AdoptionApplication::getApplicantId, userId)
                        .in(AdoptionApplication::getStatus, 0, 1)
        );
        if (count > 0) {
            throw new BusinessException("您已提交过申请");
        }

        AdoptionApplication application = new AdoptionApplication();
        application.setAdoptionId(adoptionId);
        application.setApplicantId(userId);
        application.setRealName(dto.getRealName());
        application.setPhone(dto.getPhone());
        application.setReason(dto.getReason());
        application.setExperience(dto.getExperience());
        application.setLivingCondition(dto.getLivingCondition());
        application.setStatus(0); // 待审核
        application.setCreatedTime(LocalDateTime.now());
        application.setUpdatedTime(LocalDateTime.now());
        adoptionApplicationMapper.insert(application);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveApplication(Long applicationId) {
        Long userId = SecurityUtils.getUserId();
        AdoptionApplication application = adoptionApplicationMapper.selectById(applicationId);
        if (application == null) {
            throw new BusinessException("申请不存在");
        }

        Adoption adoption = getById(application.getAdoptionId());
        if (adoption == null || !adoption.getPublisherId().equals(userId)) {
            throw new BusinessException("无权操作此申请");
        }
        if (application.getStatus() != 0) {
            throw new BusinessException("申请状态异常");
        }

        // 通过申请
        application.setStatus(1);
        application.setUpdatedTime(LocalDateTime.now());
        adoptionApplicationMapper.updateById(application);

        // 更新领养状态为已领养
        adoption.setStatus(2);
        updateById(adoption);

        // 拒绝其他申请
        adoptionApplicationMapper.selectList(
                new LambdaQueryWrapper<AdoptionApplication>()
                        .eq(AdoptionApplication::getAdoptionId, adoption.getId())
                        .eq(AdoptionApplication::getStatus, 0)
                        .ne(AdoptionApplication::getId, applicationId)
        ).forEach(app -> {
            app.setStatus(2);
            app.setRejectReason("该宠物已被他人领养");
            app.setUpdatedTime(LocalDateTime.now());
            adoptionApplicationMapper.updateById(app);
        });
    }

    @Override
    public void rejectApplication(Long applicationId, String reason) {
        Long userId = SecurityUtils.getUserId();
        AdoptionApplication application = adoptionApplicationMapper.selectById(applicationId);
        if (application == null) {
            throw new BusinessException("申请不存在");
        }

        Adoption adoption = getById(application.getAdoptionId());
        if (adoption == null || !adoption.getPublisherId().equals(userId)) {
            throw new BusinessException("无权操作此申请");
        }
        if (application.getStatus() != 0) {
            throw new BusinessException("申请状态异常");
        }

        application.setStatus(2); // 已拒绝
        application.setRejectReason(reason);
        application.setUpdatedTime(LocalDateTime.now());
        adoptionApplicationMapper.updateById(application);
    }

    private AdoptionVO convertToVO(Adoption adoption) {
        AdoptionVO vo = new AdoptionVO();
        BeanUtils.copyProperties(adoption, vo);

        // 查询发布者信息
        User publisher = userMapper.selectById(adoption.getPublisherId());
        if (publisher != null) {
            vo.setPublisherName(publisher.getNickname());
            vo.setPublisherAvatar(publisher.getAvatar());
        }

        // 查询申请数量
        Long appCount = adoptionApplicationMapper.selectCount(
                new LambdaQueryWrapper<AdoptionApplication>()
                        .eq(AdoptionApplication::getAdoptionId, adoption.getId())
        );
        vo.setApplicationCount(appCount.intValue());

        // 查询当前用户是否收藏
        Long currentUserId = SecurityUtils.getUserId();
        if (currentUserId != null) {
            Long favCount = userFavoriteMapper.selectCount(
                    new LambdaQueryWrapper<UserFavorite>()
                            .eq(UserFavorite::getUserId, currentUserId)
                            .eq(UserFavorite::getTargetType, "adoption")
                            .eq(UserFavorite::getTargetId, adoption.getId())
            );
            vo.setIsFavorited(favCount > 0);
        } else {
            vo.setIsFavorited(false);
        }

        return vo;
    }
}
