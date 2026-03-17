package com.petplatform.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petplatform.common.result.Result;
import com.petplatform.entity.CommunityPost;
import com.petplatform.entity.User;
import com.petplatform.mapper.CommunityPostMapper;
import com.petplatform.mapper.UserMapper;
import com.petplatform.vo.PostVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

/**
 * 管理后台 - 社区管理控制器
 */
@Tag(name = "管理后台-社区管理", description = "帖子列表、状态管理")
@RestController
@RequestMapping("/api/admin/community")
@RequiredArgsConstructor
public class AdminCommunityController {

    private final CommunityPostMapper communityPostMapper;
    private final UserMapper userMapper;

    @Operation(summary = "获取帖子列表（管理后台）")
    @GetMapping("/post/list")
    public Result<IPage<PostVO>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {

        LambdaQueryWrapper<CommunityPost> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(CommunityPost::getTitle, keyword)
                    .or().like(CommunityPost::getContent, keyword));
        }
        if (status != null) {
            wrapper.eq(CommunityPost::getStatus, status);
        }
        wrapper.orderByDesc(CommunityPost::getCreatedTime);

        IPage<CommunityPost> pageResult = communityPostMapper.selectPage(new Page<>(page, size), wrapper);
        IPage<PostVO> voPage = pageResult.convert(post -> {
            PostVO vo = new PostVO();
            BeanUtils.copyProperties(post, vo);
            User user = userMapper.selectById(post.getUserId());
            if (user != null) {
                vo.setUserName(user.getNickname());
                vo.setUserAvatar(user.getAvatar());
            }
            return vo;
        });
        return Result.success(voPage);
    }

    @Operation(summary = "修改帖子状态")
    @PutMapping("/post/{id}/status")
    public Result<Void> updatePostStatus(@PathVariable Long id, @RequestParam Integer status) {
        CommunityPost post = communityPostMapper.selectById(id);
        if (post == null) {
            return Result.error("帖子不存在");
        }
        post.setStatus(status);
        communityPostMapper.updateById(post);
        return Result.success();
    }
}
