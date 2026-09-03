# 厨神味道 · Spring Boot 云托管后端

基于 [WeixinCloud/wxcloudrun-springboot](https://github.com/WeixinCloud/wxcloudrun-springboot) 模板改造，提供小程序所需的全部 API。

## 技术栈

- Spring Boot 2.5 + MyBatis
- MySQL（微信云托管数据库）
- 图片存储在 MySQL `files` 表（`MEDIUMBLOB`），容器重启不丢失

## 请求头

| Header | 说明 |
|--------|------|
| `X-Client-Id` | 用户身份（微信登录后等于 openid） |
| `X-Kitchen-Id` | 当前厨房 ID（菜单/购物车/订单接口必填） |

## API 列表

### 基础

- `GET /api/health`
- `POST /api/wx/login` — 微信登录，返回 `{ clientId, openid }`

### 厨房（`/api/kitchens`）

- `GET /api/kitchens/mine` — 仅返回当前用户已加入（厨房主/成员）的厨房
- `GET /api/kitchens/{id}` — 仅成员可查看
- `POST /api/kitchens` — 创建厨房 `{ name }`（创建者成为厨房主）
- `POST /api/kitchens/join` — 通过分享链接加入 `{ kitchenId }`
- `GET /api/kitchens/{id}/preview` — 邀请预览，仅返回 `{ id, name }`，不含成员详情
- `POST /api/kitchens/{id}/join` — 路径形式加入
- `PUT /api/kitchens/{id}` — 修改厨房名称 `{ name }`（厨房主）
- `DELETE /api/kitchens/{id}` — 注销厨房（厨房主）
- `POST /api/kitchens/{id}/leave` — 退出厨房（成员）
- `GET /api/kitchens/{id}/members` — 成员列表（仅成员）
- `PUT /api/kitchens/{id}/members/{openid}/balance` — 调整成员余额（厨房主）
- `PUT /api/kitchens/{id}/my-nickname` — 设置我的昵称
- `GET /api/kitchens/{id}/my-balance` — 我的余额
- 菜单/购物车/订单接口均校验 `kitchen_members` 成员关系，非成员返回 403

创建厨房时自动初始化分组：热菜、凉菜、饮品。

### 菜单（需 `X-Kitchen-Id`，写操作需厨房主）

- `GET/POST/PUT/DELETE /api/groups`
- `GET/POST/PUT/DELETE /api/foods`
- `POST /api/foods/upload-binary`、`PUT /api/foods/{id}/upload-binary` — 二进制上传图片

### 购物车 & 订单（需 `X-Kitchen-Id` + 厨房成员）

- `GET/POST/PUT/DELETE /api/cart`
- `GET/POST /api/orders` — 下单时从成员余额扣款

### 文件

- `GET /api/files/{id}` — 读取菜品图片

## 部署到微信云托管

### 1. 推送代码

将 `springboot-server/` 目录推送到 Git 仓库（云托管关联 GitHub 后自动构建）。

### 2. 云托管控制台配置

**服务设置 → 环境变量：**

| 变量 | 值 |
|------|-----|
| `MYSQL_USERNAME` | `root` |
| `MYSQL_PASSWORD` | `r2ssgQjn` |
| `MYSQL_DATABASE` | `springboot_demo` |
| `WX_APPID` | `wx8a9c9b2f3d705f62` |
| `WX_APP_SECRET` | 你的 AppSecret |

> `MYSQL_ADDRESS` 由云托管自动注入，无需手动填写。

### 3. 初始化 / 升级数据库

**新库：** 执行 `src/main/resources/db.sql`，或使用 `container.config.json` 中的 `executeSQLs`。

**已有库（升级厨房功能）：** 在云 MySQL 控制台对 `springboot_demo` 执行 `migration-kitchen.sql`。

> 旧数据的 `kitchen_id` 为空字符串，不会出现在任何厨房中；建议创建新厨房后重新录入菜单。

### 4. 发布服务

- 端口：`80`
- 构建方式：Dockerfile
- 发布后在控制台查看**服务名称**和**环境 ID**

### 5. 配置小程序

修改 `miniprogram/utils/config.js`：

```js
const CLOUD_ENV = 'prod-xxxx'
const CLOUD_SERVICE = '你的服务名'
const PROD_BASE_URL = 'https://xxx'
```

体验版/正式版优先使用 `wx.cloud.callContainer` 调用接口（免域名白名单）。

## 本地开发（可选）

需要 JDK 8+ 和 MySQL：

```bash
export MYSQL_ADDRESS=127.0.0.1:3306
export MYSQL_USERNAME=root
export MYSQL_PASSWORD=r2ssgQjn
export MYSQL_DATABASE=springboot_demo
./mvnw spring-boot:run
```

## 目录说明

```
springboot-server/
├── Dockerfile
├── container.config.json   # 云托管模板配置
├── migration-kitchen.sql   # 已有库升级脚本
├── pom.xml
└── src/main/
    ├── java/.../controller/
    ├── java/.../service/
    ├── java/.../dao/
    └── resources/
        ├── application.yml
        ├── db.sql
        └── mapper/
```
