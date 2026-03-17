package com.petplatform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 服务/商品分类实体
 */
@Data
@TableName("service_category")
public class ServiceCategory implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String type;
    private String icon;
    private Integer sortOrder;
    private Integer status;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}
