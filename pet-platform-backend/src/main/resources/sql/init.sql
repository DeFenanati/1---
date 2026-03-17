-- ============================================
-- 城市宠物服务生态平台 - 数据库初始化脚本
-- ============================================

CREATE DATABASE IF NOT EXISTS pet_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE pet_platform;

-- -------------------------------------------
-- 1. 用户表
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
    nickname VARCHAR(50) DEFAULT '' COMMENT '昵称',
    avatar VARCHAR(500) DEFAULT '' COMMENT '头像URL',
    phone VARCHAR(20) DEFAULT '' COMMENT '手机号',
    email VARCHAR(100) DEFAULT '' COMMENT '邮箱',
    role VARCHAR(20) NOT NULL COMMENT '角色: pet_owner/service_provider/admin',
    gender TINYINT DEFAULT 0 COMMENT '性别: 0未知 1男 2女',
    bio VARCHAR(500) DEFAULT '' COMMENT '个人简介',
    address VARCHAR(255) DEFAULT '' COMMENT '地址',
    status TINYINT DEFAULT 1 COMMENT '状态: 0禁用 1正常',
    last_login_time DATETIME DEFAULT NULL COMMENT '最后登录时间',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除: 0正常 1删除',
    INDEX idx_username (username),
    INDEX idx_role (role),
    INDEX idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- -------------------------------------------
-- 2. 宠物档案表
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS pet_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    owner_id BIGINT NOT NULL COMMENT '宠物主用户ID',
    name VARCHAR(50) NOT NULL COMMENT '宠物名',
    species VARCHAR(30) NOT NULL COMMENT '物种: 猫/狗/兔/鸟/其他',
    breed VARCHAR(50) DEFAULT '' COMMENT '品种',
    gender TINYINT DEFAULT 0 COMMENT '性别: 0未知 1公 2母',
    birth_date DATE DEFAULT NULL COMMENT '出生日期',
    weight DECIMAL(5,2) DEFAULT NULL COMMENT '体重(kg)',
    color VARCHAR(30) DEFAULT '' COMMENT '毛色',
    avatar VARCHAR(500) DEFAULT '' COMMENT '宠物照片',
    photos TEXT COMMENT '多张照片JSON数组',
    health_status VARCHAR(20) DEFAULT '健康' COMMENT '健康状态: 健康/生病/康复中',
    is_neutered TINYINT DEFAULT 0 COMMENT '是否绝育: 0否 1是',
    is_vaccinated TINYINT DEFAULT 0 COMMENT '是否已接种疫苗: 0否 1是',
    vaccine_info VARCHAR(500) DEFAULT '' COMMENT '疫苗接种记录',
    medical_history TEXT COMMENT '病史记录',
    character_trait VARCHAR(255) DEFAULT '' COMMENT '性格特点',
    description TEXT COMMENT '补充描述',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_owner_id (owner_id),
    INDEX idx_species (species)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='宠物档案表';

-- -------------------------------------------
-- 3. 服务/商品分类表
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS service_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    type VARCHAR(20) NOT NULL COMMENT '分类类型: service/product',
    icon VARCHAR(255) DEFAULT '' COMMENT '图标',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态: 0禁用 1启用',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='服务/商品分类表';

-- -------------------------------------------
-- 4. 宠物服务表
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS pet_service (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    provider_id BIGINT NOT NULL COMMENT '服务商ID',
    category_id BIGINT DEFAULT NULL COMMENT '分类ID',
    title VARCHAR(100) NOT NULL COMMENT '服务标题',
    description TEXT COMMENT '服务详细描述',
    cover_image VARCHAR(500) DEFAULT '' COMMENT '封面图',
    images TEXT COMMENT '详情图片JSON数组',
    price DECIMAL(10,2) NOT NULL COMMENT '价格',
    price_unit VARCHAR(20) DEFAULT '次' COMMENT '计价单位: 次/小时/天',
    service_area VARCHAR(100) DEFAULT '' COMMENT '服务区域',
    service_type VARCHAR(30) DEFAULT '' COMMENT '服务类型: 洗澡/美容/寄养/训练/医疗/遛狗',
    duration INT DEFAULT 0 COMMENT '服务时长(分钟)',
    rating_avg DECIMAL(2,1) DEFAULT 0.0 COMMENT '平均评分',
    rating_count INT DEFAULT 0 COMMENT '评价数',
    order_count INT DEFAULT 0 COMMENT '订单数',
    status TINYINT DEFAULT 0 COMMENT '状态: 0待审核 1上架 2下架 3驳回',
    reject_reason VARCHAR(255) DEFAULT '' COMMENT '驳回原因',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_provider_id (provider_id),
    INDEX idx_category_id (category_id),
    INDEX idx_status (status),
    INDEX idx_service_type (service_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='宠物服务表';

-- -------------------------------------------
-- 5. 宠物商品表
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS product (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    provider_id BIGINT NOT NULL COMMENT '服务商ID',
    category_id BIGINT DEFAULT NULL COMMENT '分类ID',
    name VARCHAR(100) NOT NULL COMMENT '商品名称',
    description TEXT COMMENT '商品描述',
    cover_image VARCHAR(500) DEFAULT '' COMMENT '封面图',
    images TEXT COMMENT '详情图片JSON',
    price DECIMAL(10,2) NOT NULL COMMENT '价格',
    original_price DECIMAL(10,2) DEFAULT NULL COMMENT '原价',
    stock INT DEFAULT 0 COMMENT '库存',
    sales_count INT DEFAULT 0 COMMENT '销量',
    rating_avg DECIMAL(2,1) DEFAULT 0.0 COMMENT '平均评分',
    rating_count INT DEFAULT 0 COMMENT '评价数',
    status TINYINT DEFAULT 0 COMMENT '状态: 0待审核 1上架 2下架 3驳回',
    reject_reason VARCHAR(255) DEFAULT '' COMMENT '驳回原因',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_provider_id (provider_id),
    INDEX idx_category_id (category_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='宠物商品表';

-- -------------------------------------------
-- 6. 订单表
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS order_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    order_no VARCHAR(32) NOT NULL UNIQUE COMMENT '订单编号',
    user_id BIGINT NOT NULL COMMENT '下单用户(宠物主)',
    provider_id BIGINT NOT NULL COMMENT '服务商ID',
    order_type VARCHAR(20) NOT NULL COMMENT '订单类型: service/product',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '总金额',
    pay_amount DECIMAL(10,2) DEFAULT NULL COMMENT '实付金额',
    status TINYINT DEFAULT 0 COMMENT '状态: 0待支付 1已支付 2进行中 3已完成 4已取消 5已退款',
    pay_time DATETIME DEFAULT NULL COMMENT '支付时间',
    pay_method VARCHAR(20) DEFAULT '' COMMENT '支付方式',
    remark VARCHAR(500) DEFAULT '' COMMENT '备注',
    contact_name VARCHAR(50) DEFAULT '' COMMENT '联系人',
    contact_phone VARCHAR(20) DEFAULT '' COMMENT '联系电话',
    address VARCHAR(255) DEFAULT '' COMMENT '地址',
    cancel_reason VARCHAR(255) DEFAULT '' COMMENT '取消原因',
    complete_time DATETIME DEFAULT NULL COMMENT '完成时间',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_order_no (order_no),
    INDEX idx_user_id (user_id),
    INDEX idx_provider_id (provider_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- -------------------------------------------
-- 7. 订单明细表
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS order_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    item_type VARCHAR(20) NOT NULL COMMENT '类型: service/product',
    item_id BIGINT NOT NULL COMMENT '对应service或product的ID',
    item_name VARCHAR(100) DEFAULT '' COMMENT '快照名称',
    item_image VARCHAR(500) DEFAULT '' COMMENT '快照图片',
    price DECIMAL(10,2) DEFAULT NULL COMMENT '单价',
    quantity INT DEFAULT 1 COMMENT '数量',
    subtotal DECIMAL(10,2) DEFAULT NULL COMMENT '小计',
    INDEX idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单明细表';

-- -------------------------------------------
-- 8. 预约表
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS appointment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '宠物主ID',
    provider_id BIGINT NOT NULL COMMENT '服务商ID',
    service_id BIGINT NOT NULL COMMENT '服务ID',
    pet_id BIGINT DEFAULT NULL COMMENT '预约的宠物ID',
    order_id BIGINT DEFAULT NULL COMMENT '关联订单ID',
    appointment_date DATE NOT NULL COMMENT '预约日期',
    appointment_time VARCHAR(20) NOT NULL COMMENT '预约时段',
    status TINYINT DEFAULT 0 COMMENT '状态: 0待确认 1已确认 2进行中 3已完成 4已取消',
    remark VARCHAR(500) DEFAULT '' COMMENT '备注',
    cancel_reason VARCHAR(255) DEFAULT '' COMMENT '取消原因',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_provider_id (provider_id),
    INDEX idx_service_id (service_id),
    INDEX idx_appointment_date (appointment_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='预约表';

-- -------------------------------------------
-- 9. 领养发布表
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS adoption (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    publisher_id BIGINT NOT NULL COMMENT '发布者ID',
    pet_name VARCHAR(50) NOT NULL COMMENT '宠物名',
    species VARCHAR(30) DEFAULT '' COMMENT '物种',
    breed VARCHAR(50) DEFAULT '' COMMENT '品种',
    gender TINYINT DEFAULT 0 COMMENT '性别: 0未知 1公 2母',
    age VARCHAR(30) DEFAULT '' COMMENT '年龄描述',
    cover_image VARCHAR(500) DEFAULT '' COMMENT '封面图',
    images TEXT COMMENT '图片JSON',
    health_desc VARCHAR(500) DEFAULT '' COMMENT '健康描述',
    is_neutered TINYINT DEFAULT 0 COMMENT '是否绝育',
    is_vaccinated TINYINT DEFAULT 0 COMMENT '是否已接种疫苗',
    description TEXT COMMENT '领养说明',
    requirement TEXT COMMENT '领养要求',
    contact_info VARCHAR(255) DEFAULT '' COMMENT '联系方式',
    address VARCHAR(255) DEFAULT '' COMMENT '所在地',
    status TINYINT DEFAULT 0 COMMENT '状态: 0待审核 1发布中 2已领养 3已关闭',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_publisher_id (publisher_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='领养发布表';

-- -------------------------------------------
-- 10. 领养申请表
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS adoption_application (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    adoption_id BIGINT NOT NULL COMMENT '领养发布ID',
    applicant_id BIGINT NOT NULL COMMENT '申请人ID',
    real_name VARCHAR(50) DEFAULT '' COMMENT '真实姓名',
    phone VARCHAR(20) DEFAULT '' COMMENT '联系电话',
    reason TEXT COMMENT '申请理由',
    experience TEXT COMMENT '养宠经验',
    living_condition VARCHAR(255) DEFAULT '' COMMENT '居住条件',
    status TINYINT DEFAULT 0 COMMENT '状态: 0待处理 1通过 2拒绝',
    reject_reason VARCHAR(255) DEFAULT '' COMMENT '拒绝原因',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_adoption_id (adoption_id),
    INDEX idx_applicant_id (applicant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='领养申请表';

-- -------------------------------------------
-- 11. 评价表
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS review (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '评价人ID',
    order_id BIGINT NOT NULL COMMENT '关联订单ID',
    target_type VARCHAR(20) NOT NULL COMMENT '评价对象类型: service/product',
    target_id BIGINT NOT NULL COMMENT '对应service或product的ID',
    rating TINYINT NOT NULL COMMENT '评分1-5',
    content TEXT COMMENT '评价内容',
    images TEXT COMMENT '评价图片JSON',
    reply TEXT COMMENT '商家回复',
    reply_time DATETIME DEFAULT NULL COMMENT '回复时间',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_target (target_type, target_id),
    INDEX idx_order_id (order_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评价表';

-- -------------------------------------------
-- 12. 社区动态表
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS community_post (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '发布者ID',
    title VARCHAR(100) DEFAULT '' COMMENT '标题',
    content TEXT NOT NULL COMMENT '内容',
    images TEXT COMMENT '图片JSON',
    topic VARCHAR(50) DEFAULT '' COMMENT '话题标签',
    like_count INT DEFAULT 0 COMMENT '点赞数',
    comment_count INT DEFAULT 0 COMMENT '评论数',
    favorite_count INT DEFAULT 0 COMMENT '收藏数',
    view_count INT DEFAULT 0 COMMENT '浏览量',
    is_top TINYINT DEFAULT 0 COMMENT '是否置顶',
    status TINYINT DEFAULT 1 COMMENT '状态: 0隐藏 1显示',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_user_id (user_id),
    INDEX idx_topic (topic)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='社区动态表';

-- -------------------------------------------
-- 13. 评论表
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS comment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    post_id BIGINT NOT NULL COMMENT '动态ID',
    user_id BIGINT NOT NULL COMMENT '评论人ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父评论ID(支持二级评论)',
    reply_user_id BIGINT DEFAULT NULL COMMENT '被回复人ID',
    content VARCHAR(1000) NOT NULL COMMENT '评论内容',
    like_count INT DEFAULT 0 COMMENT '点赞数',
    status TINYINT DEFAULT 1 COMMENT '状态: 0隐藏 1显示',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_post_id (post_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论表';

-- -------------------------------------------
-- 14. 点赞表
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS user_like (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '点赞用户ID',
    target_type VARCHAR(20) NOT NULL COMMENT '目标类型: post/comment',
    target_id BIGINT NOT NULL COMMENT '目标ID',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_target (user_id, target_type, target_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='点赞表';

-- -------------------------------------------
-- 15. 收藏表
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS user_favorite (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '收藏用户ID',
    target_type VARCHAR(20) NOT NULL COMMENT '类型: service/product/post/adoption',
    target_id BIGINT NOT NULL COMMENT '目标ID',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_target (user_id, target_type, target_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收藏表';

-- -------------------------------------------
-- 16. 消息通知表
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS notification (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '接收者ID',
    title VARCHAR(100) DEFAULT '' COMMENT '通知标题',
    content VARCHAR(500) DEFAULT '' COMMENT '通知内容',
    type VARCHAR(30) DEFAULT '' COMMENT '类型: order/appointment/adoption/system',
    related_id BIGINT DEFAULT NULL COMMENT '关联业务ID',
    is_read TINYINT DEFAULT 0 COMMENT '是否已读: 0未读 1已读',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_is_read (is_read)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息通知表';

-- ============================================
-- 初始数据
-- ============================================

-- 管理员账号 (密码: admin123, BCrypt加密)
INSERT INTO sys_user (username, password, nickname, role, status) VALUES
('admin', '$2a$10$2lk9NABYvhsMSaqCpyoatOfoR4IWOYEKT14i53WbPoM6NnBwA4H0m', '系统管理员', 'admin', 1);

-- 测试宠物主 (密码: 123456, BCrypt加密)
INSERT INTO sys_user (username, password, nickname, role, phone, status) VALUES
('petowner', '$2a$10$Igs8iEVGqdccOqMK5blvAOe/vk7JpzcMUk8Wj9ZQyR4OC5oUULs1S', '爱宠达人', 'pet_owner', '13800138001', 1);

-- 测试服务商 (密码: 123456, BCrypt加密)
INSERT INTO sys_user (username, password, nickname, role, phone, status) VALUES
('provider', '$2a$10$Igs8iEVGqdccOqMK5blvAOe/vk7JpzcMUk8Wj9ZQyR4OC5oUULs1S', '萌宠之家宠物店', 'service_provider', '13800138002', 1);

-- 服务分类
INSERT INTO service_category (name, type, icon, sort_order) VALUES
('宠物洗澡', 'service', 'Brush', 1),
('宠物美容', 'service', 'Scissor', 2),
('宠物寄养', 'service', 'House', 3),
('宠物训练', 'service', 'Trophy', 4),
('宠物医疗', 'service', 'FirstAidKit', 5),
('遛狗服务', 'service', 'Promotion', 6),
('宠物食品', 'product', 'Food', 7),
('宠物玩具', 'product', 'Present', 8),
('宠物用品', 'product', 'Goods', 9),
('宠物服饰', 'product', 'Dress', 10);
