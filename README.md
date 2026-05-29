# 校园二手交易平台

基于 Spring Boot + Vue 前后端分离的校园二手交易平台，支持商品发布、搜索筛选、图片上传、个人商品管理等功能。

## 技术栈

| 后端            | 前端         | 部署           |
| --------------- | ------------ | -------------- |
| Spring Boot 3.x | Vue 3        | 阿里云 ECS     |
| MyBatis-Plus    | Element Plus | Nginx 反向代理 |
| MySQL 8.0       | Axios        | 域名 + HTTPS   |
| Redis           | Vuex         |                |
| JWT             | Vue Router   |                |

## 功能列表

- [x] 用户注册/登录（JWT Token 认证）
- [x] 商品发布（支持图片上传、分类选择）
- [x] 首页商品列表（搜索 + 分类筛选 + 分页）
- [x] 商品详情页（浏览量自动+1）
- [x] 我的商品管理（编辑、删除、分页）
- [x] Redis 缓存（首页商品列表缓存 5 分钟，数据变更自动刷新）
- [x] 全局异常处理（@RestControllerAdvice 统一异常拦截）
- [x] 图片本地上传 + 静态资源映射

## 项目结构

```
project/
├── campus-trade/              # 后端（Spring Boot）
│   ├── src/main/java/org/example/campustrade/
│   │   ├── controller/        # 控制器层
│   │   ├── service/           # 业务层
│   │   ├── mapper/            # 数据访问层
│   │   ├── entity/            # 实体类
│   │   ├── config/            # 配置类（JWT、跨域、全局异常、静态资源）
│   │   ├── exception/         # 自定义异常
│   │   └── util/              # 工具类
│   └── src/main/resources/
│       └── application.yml    # 配置文件
├── vue-admin-template/        # 前端（Vue 3）
│   ├── src/
│   │   ├── views/             # 页面
│   │   ├── api/               # 接口封装
│   │   ├── store/             # Vuex 状态管理
│   │   ├── router/            # 路由配置
│   │   └── utils/             # 请求拦截器
│   └── public/
└── README.md
```



### 后端
1. 安装 JDK 17、MySQL 8.0、Redis
2. 创建数据库 `campus_trade`，执行 `db/schema.sql`
3. 修改 `application.yml` 中的数据库、Redis 配置
4. `mvn clean package -DskipTests`
5. `nohup java -jar campus-trade-0.0.1-SNAPSHOT.jar > app.log 2>&1 &`

### 前端
1. `npm install`
2. 修改 `.env.production` 中的 `VUE_APP_BASE_API` 为后端地址
3. `npm run build`
4. 将 `dist/` 部署到 Nginx 即可

## 在线演示

- 前端地址：https://campus-trade.asia
- 后端 API：http://47.103.198.197:8080

> 演示账号可自行注册

## 项目亮点

1. **前后端分离**：后端纯 API，前端 Vue 单页应用，通过 Axios 交互
2. **JWT 认证**：登录后 Token 存 localStorage，请求自动带 `Authorization: Bearer token`
3. **Redis 缓存**：首页商品列表加缓存，过期时间 5 分钟，发布/编辑/删除时自动清空缓存保证一致性
4. **全局异常处理**：使用 `@RestControllerAdvice` 统一拦截异常，Controller 层无 try-catch，代码更整洁
5. **权限校验**：编辑/删除商品时校验当前用户是否为发布者，防止篡改他人数据
6. **图片上传**：本地上传到服务器，返回完整 URL，前端直接展示

## 联系方式

- 邮箱：你的邮箱@example.com