package com.petplatform.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PostVO {
    private Long id;
    private Long userId;
    private String userName;
    private String userAvatar;
    private String title;
    private String content;
    private String images;
    private String topic;
    private Integer likeCount;
    private Integer commentCount;
    private Integer favoriteCount;
    private Integer viewCount;
    private Integer isTop;
    private Integer status;
    private LocalDateTime createdTime;
    private Boolean isLiked;
    private Boolean isFavorited;
}
