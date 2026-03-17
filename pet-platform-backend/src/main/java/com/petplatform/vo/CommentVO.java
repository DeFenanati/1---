package com.petplatform.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class CommentVO {
    private Long id;
    private Long postId;
    private Long userId;
    private String userName;
    private String userAvatar;
    private Long parentId;
    private Long replyUserId;
    private String replyUserName;
    private String content;
    private Integer likeCount;
    private LocalDateTime createdTime;
    private Boolean isLiked;
    private List<CommentVO> children;
}
