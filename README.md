# 微信小程序网上购物系统

一个用于毕业设计、课程项目和项目演示的微信小程序电商系统。项目采用前后端分离架构，包含微信小程序用户端、React 管理后台、Spring Boot + MyBatis 后端服务，以及 MySQL 数据库脚本。

项目演示视频： [微信小程序网上购物系统项目演示｜Spring Boot+MyBatis+MySQL - 哔哩哔哩](https://b23.tv/cqYiLRp)

## 项目截图

### 微信小程序端

#### 首页与商品浏览

![首页与商品浏览](docs/screenshots/miniprogram-flow.png)

#### 商品详情

![商品详情](docs/screenshots/miniprogram-detail.png)

#### 购物车与提交订单

![购物车与提交订单](docs/screenshots/miniprogram-order-flow.png)

### 管理后台

![管理后台概览](docs/screenshots/admin-overview.png)

#### 商品管理

![商品管理](docs/screenshots/admin-products.png)

#### 订单管理

![订单管理](docs/screenshots/admin-orders.png)

## 功能概览

### 用户端

- 模拟微信登录与用户资料维护。
- 首页 Banner、推荐商品、商品分类、商品搜索。
- 商品详情、SKU、收藏、购物车。
- 收货地址管理、优惠券领取与选择。
- 下单、模拟支付、订单列表、订单详情。
- 订单取消、确认收货、评价发布。

### 管理端

- 运营概览：订单、销售额、待发货、系统状态、趋势图与库存预警。
- 商品管理：商品列表、上下架、库存与推荐状态。
- 分类管理：分类列表、新增、编辑、删除。
- 订单管理：订单查询、订单详情、发货与物流单号维护。
- 用户管理：用户列表、启用/禁用。
- 优惠券管理：创建、编辑、发放数量与有效期维护。
- 评价管理：评价列表与删除。
- Banner 管理：广告位列表、新增、编辑、删除。

## 技术栈

| 模块 | 技术 |
| --- | --- |
| 小程序端 | 微信小程序原生 WXML / WXSS / JavaScript |
| 管理后台 | React、Vite、CSS Modules 风格拆分 |
| 后端服务 | Spring Boot 3、MyBatis、JWT、MySQL Driver |
| 数据库 | MySQL 8 |
| 本地环境 | Docker Compose、Maven、Node.js |

## 目录结构

```text
.
├── admin-web/               # React + Vite 管理后台
├── backend/                 # Spring Boot 后端服务
├── database/                # schema.sql 与 seed.sql
├── docs/screenshots/        # README 展示截图
├── miniprogram/             # 微信小程序源码
├── docker-compose.yml       # MySQL 本地开发环境
└── README.md
```

## 数据库设计

`database/schema.sql` 是当前数据库结构的源文件，主要包含 15 张业务表：

| 表名 | 说明 |
| --- | --- |
| `user` | 用户、管理员、微信 openid、状态信息 |
| `banner` | 首页轮播图 |
| `category` | 商品分类 |
| `product` | 商品主表 |
| `product_image` | 商品详情图和轮播图 |
| `product_sku` | 商品规格、价格和库存 |
| `cart` | 购物车 |
| `address` | 收货地址 |
| `orders` | 订单主表 |
| `order_item` | 订单明细 |
| `review` | 商品评价 |
| `favorite` | 商品收藏 |
| `coupon` | 优惠券 |
| `user_coupon` | 用户优惠券领取和使用记录 |
| `admin_log` | 管理端操作日志 |

## 本地运行

### 1. 环境要求

- JDK 17+
- Maven 3.8+
- Node.js 18+
- MySQL 8 或 Docker Desktop
- 微信开发者工具

### 2. 启动数据库

使用 Docker Compose 启动 MySQL：

```bash
docker compose up -d
```

默认会创建 `wechat_shop` 数据库，并执行：

- `database/schema.sql`
- `database/seed.sql`

如果不用 Docker，也可以手动导入：

```bash
mysql -uroot -proot -P3307 < database/schema.sql
mysql -uroot -proot -P3307 < database/seed.sql
```

### 3. 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端默认地址：

```text
http://localhost:8080/api
```

常用环境变量：

| 变量 | 默认值 | 说明 |
| --- | --- | --- |
| `DB_URL` | `jdbc:mysql://localhost:3307/wechat_shop...` | MySQL 连接地址 |
| `DB_USERNAME` | `root` | 数据库用户名 |
| `DB_PASSWORD` | `root` | 数据库密码 |
| `JWT_SECRET` | `change-this-secret-in-production` | JWT 签名密钥，生产环境必须修改 |
| `JWT_TTL_HOURS` | `168` | Token 有效时间 |
| `MOCK_WECHAT_LOGIN` | `true` | 是否启用模拟微信登录 |
| `WECHAT_APP_ID` | 空 | 真实微信小程序 AppID |
| `WECHAT_APP_SECRET` | 空 | 真实微信小程序 AppSecret |

### 4. 启动管理后台

```bash
cd admin-web
npm install
npm run dev
```

管理后台默认通过 `code=admin` 进行模拟管理员登录，种子数据中包含 `mock_admin` 管理员用户。

如果后端地址不是 `http://localhost:8080/api`，可以设置：

```bash
VITE_API_BASE=http://你的后端地址/api npm run dev
```

### 5. 启动微信小程序

1. 打开微信开发者工具。
2. 导入 `miniprogram` 目录。
3. 使用测试号或自己的小程序 AppID。
4. 确认 `miniprogram/app.js` 中的 `apiBase` 指向后端地址。

当前 `miniprogram/project.config.json` 使用 `touristappid`，公开仓库不包含个人 AppID。使用自己的小程序时，可在微信开发者工具中重新配置 AppID。

## 接口验证

模拟普通用户登录：

```bash
curl -X POST http://localhost:8080/api/user/login \
  -H 'content-type: application/json' \
  -d '{"code":"demo","nickname":"演示用户"}'
```

模拟管理员登录：

```bash
curl -X POST http://localhost:8080/api/user/login \
  -H 'content-type: application/json' \
  -d '{"code":"admin","nickname":"系统管理员"}'
```

管理员 Token 返回后，可访问：

```bash
curl http://localhost:8080/api/admin/dashboard \
  -H "Authorization: Bearer <你的 token>"
```

## 主要接口

### 用户与商品

- `POST /api/user/login`：登录。
- `GET /api/user/profile`：当前用户信息。
- `PUT /api/user/profile`：更新用户信息。
- `GET /api/product/list`：商品列表。
- `GET /api/product/{id}`：商品详情。
- `GET /api/category/list`：分类列表。
- `GET /api/banner/list`：Banner 列表。

### 购物车、地址、优惠券、订单

- `POST /api/cart/add`：加入购物车。
- `GET /api/cart/list`：购物车列表。
- `PUT /api/cart/update`：更新购物车数量或选中状态。
- `DELETE /api/cart/delete`：删除购物车商品。
- `GET /api/address/list`：地址列表。
- `POST /api/address`：新增地址。
- `PUT /api/address/{id}`：编辑地址。
- `PUT /api/address/{id}/default`：设为默认地址。
- `GET /api/coupon/available`：可领取优惠券。
- `POST /api/coupon/claim/{id}`：领取优惠券。
- `GET /api/coupon/mine`：我的优惠券。
- `POST /api/order/create`：创建订单。
- `GET /api/order/list`：订单列表。
- `POST /api/order/{id}/pay`：模拟支付。
- `POST /api/order/{id}/receive`：确认收货。
- `POST /api/review`：发布评价。

### 管理后台

- `GET /api/admin/dashboard`：运营概览。
- `GET /api/admin/product/list`：商品管理列表。
- `POST /api/admin/product`：新增商品。
- `PUT /api/admin/product/{id}`：编辑商品。
- `PUT /api/admin/product/{id}/status`：上下架。
- `GET /api/admin/order/list`：订单管理列表。
- `POST /api/admin/order/{id}/ship`：发货。
- `GET /api/admin/user/list`：用户管理列表。
- `PUT /api/admin/user/{id}/status`：启用或禁用用户。
- `GET /api/admin/coupon/list`：优惠券列表。
- `POST /api/admin/coupon`：新增优惠券。
- `GET /api/admin/review/list`：评价列表。
- `GET /api/admin/banner/list`：Banner 列表。

## 生产部署注意事项

- 修改 `JWT_SECRET`，不要使用默认值。
- 将 `MOCK_WECHAT_LOGIN` 设置为 `false`。
- 配置真实 `WECHAT_APP_ID` 和 `WECHAT_APP_SECRET`。
- 后端 API 需要 HTTPS 域名，并在微信公众平台配置服务器域名白名单。
- 数据库账号不要使用 root，建议创建最小权限账号。
- 真实支付需要接入微信支付，本项目当前只实现模拟支付流程。
- 上传目录 `uploads/` 不应提交到 Git，生产环境需要对象存储或独立文件服务。

## 适用场景

- 毕业设计项目展示。
- Spring Boot + MyBatis 电商项目学习。
- 微信小程序商城课程设计。
- 前后端分离项目源码参考。

## 许可说明

本仓库用于学习、课程设计和毕业设计展示。若用于真实商业环境，请补充真实支付、生产级鉴权、日志审计、对象存储、HTTPS 域名和安全配置。

如需定制，欢迎联系绿泡泡：lhm40491323
