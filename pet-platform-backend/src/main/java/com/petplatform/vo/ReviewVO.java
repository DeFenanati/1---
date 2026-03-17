package com.petplatform.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReviewVO {
    private Long id;
    private Long userId;
    private String userName;
    private String userAvatar;
    private Long orderId;
    private String targetType;
    private Long targetId;
    private Integer rating;
    private String content;
    private String images;
    private String reply;
    private LocalDateTime replyTime;
    private LocalDateTime createdTime;
}
