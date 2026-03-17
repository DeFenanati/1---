package com.petplatform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petplatform.common.exception.BusinessException;
import com.petplatform.dto.CommentDTO;
import com.petplatform.dto.PostDTO;
import com.petplatform.entity.*;
import com.petplatform.mapper.*;
import com.petplatform.security.SecurityUtils;
import com.petplatform.service.CommunityService;
import com.petplatform.vo.CommentVO;
import com.petplatform.vo.PostVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 社区服务实现类
 */
@Service
@RequiredArgsConstructor
public class CommunityServiceImpl implements CommunityService {

    private final CommunityPostMapper communityPostMapper;
    private final CommentMapper commentMapper;
    private final UserLikeMapper userLikeMapper;
    private final UserFavoriteMapper userFavoriteMapper;
    private final UserMapper userMapper;

    @Override
    public void publishPost(PostDTO dto) {
        Long userId = SecurityUtils.getUserId();
        CommunityPost post = new CommunityPost();
        BeanUtils.copyProperties(dto, post);
        post.setUserId(userId);
        post.setLikeCount(0);
        post.setCommentCount(0);
        post.setFavoriteCount(0);
        post.setViewCount(0);
        post.setIsTop(0);
        post.setStatus(1); // 正常状态
        communityPostMapper.insert(post);
    }

    @Override
    public void deletePost(Long id) {
        Long userId = SecurityUtils.getUserId();
        CommunityPost post = communityPostMapper.selectById(id);
        if (post == null) {
            throw new BusinessException("帖子不存在");
        }
        if (!post.getUserId().equals(userId) && !SecurityUtils.isAdmin()) {
            throw new BusinessException("无权删除此帖子");
        }
        communityPostMapper.deleteById(id);
    }

    @Override
    public PostVO getPostDetail(Long id) {
        CommunityPost post = communityPostMapper.selectById(id);
        if (post == null) {
            throw new BusinessException("帖子不存在");
        }
        // 增加浏览量
        post.setViewCount(post.getViewCount() + 1);
        communityPostMapper.updateById(post);

        return convertPostToVO(post);
    }

    @Override
    public IPage<PostVO> getPostList(Integer page, Integer size, String topic) {
        LambdaQueryWrapper<CommunityPost> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CommunityPost::getStatus, 1);

        if (topic != null && !topic.isEmpty()) {
            wrapper.eq(CommunityPost::getTopic, topic);
        }
        wrapper.orderByDesc(CommunityPost::getIsTop)
                .orderByDesc(CommunityPost::getCreatedTime);

        IPage<CommunityPost> pageResult = communityPostMapper.selectPage(new Page<>(page, size), wrapper);
        return pageResult.convert(this::convertPostToVO);
    }

    @Override
    public IPage<PostVO> getMyPosts(Integer page, Integer size) {
        Long userId = SecurityUtils.getUserId();
        LambdaQueryWrapper<CommunityPost> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CommunityPost::getUserId, userId)
                .orderByDesc(CommunityPost::getCreatedTime);

        IPage<CommunityPost> pageResult = communityPostMapper.selectPage(new Page<>(page, size), wrapper);
        return pageResult.convert(this::convertPostToVO);
    }

    @Override
    public void addComment(CommentDTO dto) {
        Long userId = SecurityUtils.getUserId();

        // 校验帖子是否存在
        CommunityPost post = communityPostMapper.selectById(dto.getPostId());
        if (post == null) {
            throw new BusinessException("帖子不存在");
        }

        Comment comment = new Comment();
        comment.setPostId(dto.getPostId());
        comment.setUserId(userId);
        comment.setParentId(dto.getParentId());
        comment.setReplyUserId(dto.getReplyUserId());
        comment.setContent(dto.getContent());
        comment.setLikeCount(0);
        comment.setStatus(1);
        commentMapper.insert(comment);

        // 更新帖子评论数
        post.setCommentCount(post.getCommentCount() + 1);
        communityPostMapper.updateById(post);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Long id) {
        Long userId = SecurityUtils.getUserId();
        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new BusinessException("评论不存在");
        }
        if (!comment.getUserId().equals(userId) && !SecurityUtils.isAdmin()) {
            throw new BusinessException("无权删除此评论");
        }

        // 删除评论（逻辑删除）
        commentMapper.deleteById(id);

        // 更新帖子评论数
        CommunityPost post = communityPostMapper.selectById(comment.getPostId());
        if (post != null) {
            post.setCommentCount(Math.max(0, post.getCommentCount() - 1));
            communityPostMapper.updateById(post);
        }
    }

    @Override
    public List<CommentVO> getPostComments(Long postId) {
        // 查询所有评论
        List<Comment> comments = commentMapper.selectList(
                new LambdaQueryWrapper<Comment>()
                        .eq(Comment::getPostId, postId)
                        .eq(Comment::getStatus, 1)
                        .orderByAsc(Comment::getCreatedTime)
        );

        // 转为VO
        List<CommentVO> allVOs = comments.stream().map(this::convertCommentToVO).collect(Collectors.toList());

        // 构建树形结构
        Map<Long, CommentVO> voMap = new LinkedHashMap<>();
        for (CommentVO vo : allVOs) {
            voMap.put(vo.getId(), vo);
        }

        List<CommentVO> rootComments = new ArrayList<>();
        for (CommentVO vo : allVOs) {
            if (vo.getParentId() == null || vo.getParentId() == 0) {
                rootComments.add(vo);
            } else {
                CommentVO parent = voMap.get(vo.getParentId());
                if (parent != null) {
                    if (parent.getChildren() == null) {
                        parent.setChildren(new ArrayList<>());
                    }
                    parent.getChildren().add(vo);
                } else {
                    rootComments.add(vo);
                }
            }
        }

        return rootComments;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleLike(String targetType, Long targetId) {
        Long userId = SecurityUtils.getUserId();

        // 查询是否已点赞
        LambdaQueryWrapper<UserLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserLike::getUserId, userId)
                .eq(UserLike::getTargetType, targetType)
                .eq(UserLike::getTargetId, targetId);

        UserLike existing = userLikeMapper.selectOne(wrapper);
        if (existing != null) {
            // 取消点赞
            userLikeMapper.deleteById(existing.getId());
            updateLikeCount(targetType, targetId, -1);
        } else {
            // 点赞
            UserLike userLike = new UserLike();
            userLike.setUserId(userId);
            userLike.setTargetType(targetType);
            userLike.setTargetId(targetId);
            userLike.setCreatedTime(LocalDateTime.now());
            userLikeMapper.insert(userLike);
            updateLikeCount(targetType, targetId, 1);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleFavorite(String targetType, Long targetId) {
        Long userId = SecurityUtils.getUserId();

        LambdaQueryWrapper<UserFavorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFavorite::getUserId, userId)
                .eq(UserFavorite::getTargetType, targetType)
                .eq(UserFavorite::getTargetId, targetId);

        UserFavorite existing = userFavoriteMapper.selectOne(wrapper);
        if (existing != null) {
            // 取消收藏
            userFavoriteMapper.deleteById(existing.getId());
            updateFavoriteCount(targetType, targetId, -1);
        } else {
            // 收藏
            UserFavorite favorite = new UserFavorite();
            favorite.setUserId(userId);
            favorite.setTargetType(targetType);
            favorite.setTargetId(targetId);
            favorite.setCreatedTime(LocalDateTime.now());
            userFavoriteMapper.insert(favorite);
            updateFavoriteCount(targetType, targetId, 1);
        }
    }

    @Override
    public IPage<?> getMyFavorites(Integer page, Integer size, String type) {
        Long userId = SecurityUtils.getUserId();
        LambdaQueryWrapper<UserFavorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFavorite::getUserId, userId);
        if (type != null && !type.isEmpty()) {
            wrapper.eq(UserFavorite::getTargetType, type);
        }
        wrapper.orderByDesc(UserFavorite::getCreatedTime);
        IPage<UserFavorite> favPage = userFavoriteMapper.selectPage(new Page<>(page, size), wrapper);

        // For post type, convert to PostVO with user info
        if ("post".equals(type)) {
            List<Long> postIds = favPage.getRecords().stream()
                    .map(UserFavorite::getTargetId)
                    .collect(Collectors.toList());
            if (!postIds.isEmpty()) {
                List<CommunityPost> posts = communityPostMapper.selectBatchIds(postIds);
                Map<Long, CommunityPost> postMap = posts.stream()
                        .collect(Collectors.toMap(CommunityPost::getId, p -> p, (a, b) -> a));
                List<PostVO> voList = favPage.getRecords().stream()
                        .map(fav -> {
                            CommunityPost p = postMap.get(fav.getTargetId());
                            if (p != null) return convertPostToVO(p);
                            return null;
                        })
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList());
                IPage<PostVO> voPage = new Page<>(favPage.getCurrent(), favPage.getSize(), favPage.getTotal());
                voPage.setRecords(voList);
                return voPage;
            }
        }
        return favPage;
    }

    /**
     * 更新点赞计数
     */
    private void updateLikeCount(String targetType, Long targetId, int delta) {
        if ("post".equals(targetType)) {
            CommunityPost post = communityPostMapper.selectById(targetId);
            if (post != null) {
                post.setLikeCount(Math.max(0, post.getLikeCount() + delta));
                communityPostMapper.updateById(post);
            }
        } else if ("comment".equals(targetType)) {
            Comment comment = commentMapper.selectById(targetId);
            if (comment != null) {
                comment.setLikeCount(Math.max(0, comment.getLikeCount() + delta));
                commentMapper.updateById(comment);
            }
        }
    }

    /**
     * 更新收藏计数
     */
    private void updateFavoriteCount(String targetType, Long targetId, int delta) {
        if ("post".equals(targetType)) {
            CommunityPost post = communityPostMapper.selectById(targetId);
            if (post != null) {
                post.setFavoriteCount(Math.max(0, post.getFavoriteCount() + delta));
                communityPostMapper.updateById(post);
            }
        }
    }

    private PostVO convertPostToVO(CommunityPost post) {
        PostVO vo = new PostVO();
        BeanUtils.copyProperties(post, vo);

        // 查询用户信息
        User user = userMapper.selectById(post.getUserId());
        if (user != null) {
            vo.setUserName(user.getNickname());
            vo.setUserAvatar(user.getAvatar());
        }

        // 查询当前用户是否点赞/收藏
        Long currentUserId = SecurityUtils.getUserId();
        if (currentUserId != null) {
            Long likeCount = userLikeMapper.selectCount(
                    new LambdaQueryWrapper<UserLike>()
                            .eq(UserLike::getUserId, currentUserId)
                            .eq(UserLike::getTargetType, "post")
                            .eq(UserLike::getTargetId, post.getId())
            );
            vo.setIsLiked(likeCount > 0);

            Long favCount = userFavoriteMapper.selectCount(
                    new LambdaQueryWrapper<UserFavorite>()
                            .eq(UserFavorite::getUserId, currentUserId)
                            .eq(UserFavorite::getTargetType, "post")
                            .eq(UserFavorite::getTargetId, post.getId())
            );
            vo.setIsFavorited(favCount > 0);
        } else {
            vo.setIsLiked(false);
            vo.setIsFavorited(false);
        }

        return vo;
    }

    private CommentVO convertCommentToVO(Comment comment) {
        CommentVO vo = new CommentVO();
        BeanUtils.copyProperties(comment, vo);

        // 查询评论用户信息
        User user = userMapper.selectById(comment.getUserId());
        if (user != null) {
            vo.setUserName(user.getNickname());
            vo.setUserAvatar(user.getAvatar());
        }

        // 查询回复目标用户
        if (comment.getReplyUserId() != null) {
            User replyUser = userMapper.selectById(comment.getReplyUserId());
            if (replyUser != null) {
                vo.setReplyUserName(replyUser.getNickname());
            }
        }

        // 查询当前用户是否点赞
        Long currentUserId = SecurityUtils.getUserId();
        if (currentUserId != null) {
            Long likeCount = userLikeMapper.selectCount(
                    new LambdaQueryWrapper<UserLike>()
                            .eq(UserLike::getUserId, currentUserId)
                            .eq(UserLike::getTargetType, "comment")
                            .eq(UserLike::getTargetId, comment.getId())
            );
            vo.setIsLiked(likeCount > 0);
        } else {
            vo.setIsLiked(false);
        }

        return vo;
    }
}
