# 城市宠物服务生态平台

基于 SpringBoot 3.2.0 + Vue3 + Element Plus + MySQL 8.0 + MyBatis-Plus 的全栈宠物服务平台。

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端框架 | SpringBoot 3.2.0 |
| ORM | MyBatis-Plus 3.5.5 |
| 数据库 | MySQL 8.0 |
| 缓存 | Redis (可选) |
| 认证 | JWT (jjwt 0.12.3) |
| API文档 | Knife4j 4.3.0 |
| 前端框架 | Vue 3 + Vite |
| UI组件库 | Element Plus |
| 状态管理 | Pinia |
| 图表 | ECharts |
| 部署 | Docker + Nginx |

## 项目结构

```
├── pet-platform-backend/       # 后端 SpringBoot 项目
│   ├── src/main/java/com/petplatform/
│   │   ├── config/             # 配置类
│   │   ├── common/             # 统一响应、异常、常量
│   │   ├── security/           # JWT 认证
│   │   ├── entity/             # 实体类 (16个)
│   │   ├── dto/                # 请求DTO
│   │   ├── vo/                 # 响应VO
│   │   ├── mapper/             # MyBatis-Plus Mapper
│   │   ├── service/impl/       # 业务逻辑
│   │   ├── controller/         # API控制器
│   │   └── utils/              # 工具类
│   └── src/main/resources/
│       ├── application.yml     # 配置文件
│       └── sql/init.sql        # 建库建表SQL
│
├── pet-platform-frontend/      # 前端 Vue3 项目
│   └── src/
│       ├── api/                # 接口请求
│       ├── components/         # 公共组件
│       ├── views/              # 页面视图 (30+页面)
│       ├── router/             # 路由+守卫
│       └── stores/             # Pinia 状态管理
│
├── docker-compose.yml          # Docker 编排
└── nginx/nginx.conf            # Nginx 配置
```

## 功能模块

| 模块 | 功能说明 |
|------|---------|
| 多角色认证 | 宠物主/服务商/管理员注册登录，JWT认证，权限控制 |
| 宠物档案 | 全维度宠物信息管理（健康、疫苗、性格、照片等） |
| 服务管理 | 服务商发布服务，多维度搜索筛选，分类管理 |
| 商品管理 | 商品发布/上下架，搜索筛选，库存管理 |
| 在线预约 | 时段选择，预约状态流转，服务商确认 |
| 订单系统 | 订单创建/支付/取消/完成，模拟支付 |
| 宠物领养 | 领养信息发布，申请/审批流程 |
| 社区互动 | 动态发布，评论/点赞/收藏 |
| 服务评价 | 多维度评分，文字+图片评价 |
| 管理后台 | 数据面板，用户管理，服务/商品/领养审核，内容管理 |

## 快速启动

### 环境要求

- JDK 17+
- Node.js 18+
- MySQL 8.0

### 1. 初始化数据库

```bash
# 登录 MySQL，执行建库建表脚本
mysql -u root -p123456 < pet-platform-backend/src/main/resources/sql/init.sql
```

### 2. 启动后端

```bash
cd pet-platform-backend

# Windows
mvnw.cmd spring-boot:run

# Linux/Mac
./mvnw spring-boot:run
```

后端启动后访问: http://localhost:8080/doc.html (接口文档)

### 3. 启动前端

```bash
cd pet-platform-frontend
npm install
npm run dev
```

前端启动后访问: http://localhost:5173

### Docker 一键部署

```bash
# 先构建前端
cd pet-platform-frontend && npm run build && cd ..

# 启动所有服务
docker-compose up -d
```

访问: http://localhost

## 测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |
| 宠物主 | petowner | 123456 |
| 服务商 | provider | 123456 |

## 数据库 (16张表)

sys_user, pet_info, service_category, pet_service, product, order_info, order_item, appointment, adoption, adoption_application, review, community_post, comment, user_like, user_favorite, notification
