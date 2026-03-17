package com.petplatform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petplatform.dto.CommentDTO;
import com.petplatform.dto.PostDTO;
import com.petplatform.vo.CommentVO;
import com.petplatform.vo.PostVO;

import java.util.List;

/**
 * 社区服务接口
 */
public interface CommunityService {

    /**
     * 发布帖子
     */
    void publishPost(PostDTO dto);

    /**
     * 删除帖子
     */
    void deletePost(Long id);

    /**
     * 获取帖子详情
     */
    PostVO getPostDetail(Long id);

    /**
     * 获取帖子列表
     */
    IPage<PostVO> getPostList(Integer page, Integer size, String topic);

    /**
     * 获取我的帖子
     */
    IPage<PostVO> getMyPosts(Integer page, Integer size);

    /**
     * 添加评论
     */
    void addComment(CommentDTO dto);

    /**
     * 删除评论
     */
    void deleteComment(Long id);

    /**
     * 获取帖子评论列表（树形结构）
     */
    List<CommentVO> getPostComments(Long postId);

    /**
     * 点赞/取消点赞
     */
    void toggleLike(String targetType, Long targetId);

    /**
     * 收藏/取消收藏
     */
    void toggleFavorite(String targetType, Long targetId);

    /**
     * 获取我的收藏
     */
    IPage<?> getMyFavorites(Integer page, Integer size, String type);
}
