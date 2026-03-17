package com.petplatform.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petplatform.common.result.Result;
import com.petplatform.dto.CommentDTO;
import com.petplatform.dto.PostDTO;
import com.petplatform.service.CommunityService;
import com.petplatform.vo.CommentVO;
import com.petplatform.vo.PostVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 社区控制器
 */
@Tag(name = "社区管理", description = "帖子、评论、点赞、收藏")
@RestController
@RequestMapping("/api/community")
@RequiredArgsConstructor
public class CommunityController {

    private final CommunityService communityService;

    @Operation(summary = "发布帖子")
    @PostMapping("/post")
    public Result<Void> publishPost(@Valid @RequestBody PostDTO dto) {
        communityService.publishPost(dto);
        return Result.success();
    }

    @Operation(summary = "删除帖子")
    @DeleteMapping("/post/{id}")
    public Result<Void> deletePost(@PathVariable Long id) {
        communityService.deletePost(id);
        return Result.success();
    }

    @Operation(summary = "获取帖子详情")
    @GetMapping("/post/{id}")
    public Result<PostVO> getPostDetail(@PathVariable Long id) {
        return Result.success(communityService.getPostDetail(id));
    }

    @Operation(summary = "获取帖子列表")
    @GetMapping("/post/list")
    public Result<IPage<PostVO>> getPostList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String topic) {
        return Result.success(communityService.getPostList(page, size, topic));
    }

    @Operation(summary = "获取我的帖子")
    @GetMapping("/post/my")
    public Result<IPage<PostVO>> getMyPosts(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(communityService.getMyPosts(page, size));
    }

    @Operation(summary = "发布评论")
    @PostMapping("/comment")
    public Result<Void> addComment(@Valid @RequestBody CommentDTO dto) {
        communityService.addComment(dto);
        return Result.success();
    }

    @Operation(summary = "删除评论")
    @DeleteMapping("/comment/{id}")
    public Result<Void> deleteComment(@PathVariable Long id) {
        communityService.deleteComment(id);
        return Result.success();
    }

    @Operation(summary = "获取帖子评论列表")
    @GetMapping("/post/{id}/comments")
    public Result<List<CommentVO>> getPostComments(@PathVariable Long id) {
        return Result.success(communityService.getPostComments(id));
    }

    @Operation(summary = "点赞/取消点赞")
    @PostMapping("/like")
    public Result<Void> toggleLike(@RequestParam String targetType, @RequestParam Long targetId) {
        communityService.toggleLike(targetType, targetId);
        return Result.success();
    }

    @Operation(summary = "收藏/取消收藏")
    @PostMapping("/favorite")
    public Result<Void> toggleFavorite(@RequestParam String targetType, @RequestParam Long targetId) {
        communityService.toggleFavorite(targetType, targetId);
        return Result.success();
    }

    @Operation(summary = "获取我的收藏")
    @GetMapping("/favorite/my")
    public Result<?> getMyFavorites(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String type) {
        return Result.success(communityService.getMyFavorites(page, size, type));
    }
}
