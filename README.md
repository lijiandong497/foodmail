# 膳选集市 · Spring Boot 云托管后端

基于 [WeixinCloud/wxcloudrun-springboot](https://github.com/WeixinCloud/wxcloudrun-springboot) 模板改造，提供小程序所需的全部 API。

## 技术栈

- Spring Boot 2.5 + MyBatis
- MySQL（微信云托管数据库）
- 图片存储在 MySQL `files` 表（`MEDIUMBLOB`），容器重启不丢失

## API 列表

与 Node 版保持一致：

- `GET /api/health`
- `POST /api/wx/login`
- `GET/POST/PUT/DELETE /api/groups`
- `GET/POST/PUT/DELETE /api/foods`
- `GET/POST/PUT/DELETE /api/cart`
- `GET/POST /api/orders`
- `GET /api/files/{id}`（读取菜品图片）

## 部署到微信云托管

### 1. 推送代码

将 `springboot-server/` 目录推送到你的 Git 仓库（或直接在云托管控制台关联 GitHub 仓库）。

### 2. 云托管控制台配置

**服务设置 → 环境变量：**

| 变量 | 值 |
|------|-----|
| `MYSQL_USERNAME` | `root` |
| `MYSQL_PASSWORD` | `r2ssgQjn` |
| `MYSQL_DATABASE` | `food_mall` |
| `WX_APPID` | `wx8a9c9b2f3d705f62` |
| `WX_APP_SECRET` | 你的 AppSecret |

> `MYSQL_ADDRESS` 由云托管自动注入，无需手动填写。

### 3. 初始化数据库

在云托管 MySQL 控制台执行 `src/main/resources/db.sql`，或使用 `container.config.json` 中的 `executeSQLs`（首次模板部署会自动执行）。

### 4. 发布服务

- 端口：`80`
- 构建方式：Dockerfile（已包含）
- 发布后在控制台查看**服务名称**和**环境 ID**

### 5. 配置小程序

修改 `miniprogram/utils/config.js`：

```js
const CLOUD_ENV = 'prod-xxxx'           // 云托管环境 ID
const CLOUD_SERVICE = '你的服务名'       // 云托管服务名称
const PROD_BASE_URL = 'https://xxx'     // 公网访问地址（上传图片需要）
```

在 `miniprogram/app.js` 中已支持 `wx.cloud` 初始化（见下方）。

体验版/正式版会优先使用 `wx.cloud.callContainer` 调用接口（免域名白名单）。

图片上传使用 `PROD_BASE_URL`，需在公众平台配置 **uploadFile 合法域名**。

## 本地开发（可选）

需要 JDK 8+ 和 MySQL：

```bash
# 创建数据库并执行 db.sql
export MYSQL_ADDRESS=127.0.0.1:3306
export MYSQL_USERNAME=root
export MYSQL_PASSWORD=r2ssgQjn
export MYSQL_DATABASE=food_mall
./mvnw spring-boot:run
```

## 目录说明

```
springboot-server/
├── Dockerfile
├── container.config.json   # 云托管模板配置
├── pom.xml
└── src/main/
    ├── java/.../controller/   # API 控制器
    ├── java/.../service/      # 业务逻辑
    ├── java/.../dao/          # MyBatis Mapper
    └── resources/
        ├── application.yml
        ├── db.sql               # 建表脚本
        └── mapper/              # SQL 映射
```
