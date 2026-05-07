# 微信小程序网上购物系统

这是一个前后端分离的微信小程序购物系统实现，目录分为：

- `backend`：Spring Boot 3 + MyBatis 注解 Mapper + JWT 鉴权 + MySQL 8。
- `miniprogram`：微信小程序原生 WXML / WXSS / JavaScript。
- `admin-web`：独立 React + Vite 管理后台。
- `database`：MySQL 建表与种子数据脚本。

## 已实现范围

- 普通用户：模拟微信登录、商品浏览、分类筛选、搜索、收藏、购物车、地址、优惠券、下单、模拟支付、订单状态、物流单号、确认收货、评价。
- 管理员：运营概览、商品上下架、订单发货、用户禁用/启用、优惠券创建、分类列表、评价列表、Banner 列表、库存监控。
- 数据库：原设计 13 张表基础上补充 `product_sku` 和 `banner`，订单表使用 `orders` 避免 SQL 关键字冲突。
- 支付：按你的确认仅做模拟支付，不接真实微信支付。
- 物流：当前实现为物流公司 + 单号 + 模拟轨迹，不依赖第三方物流 API。

## 启动方式

1. 启动 MySQL 8.0，端口映射到 `3307`：

```bash
docker compose up -d
```

如果你不用 Docker，也可以手动执行：

```bash
mysql -uroot -proot -P3307 < database/schema.sql
mysql -uroot -proot -P3307 < database/seed.sql
```

2. 启动后端：

```bash
cd backend
mvn spring-boot:run
```

后端默认地址是 `http://localhost:8080/api`。

3. 启动管理后台：

```bash
cd admin-web
npm install
npm run dev
```

管理后台会自动使用 `code=admin` 登录；种子数据里 `mock_admin` 是管理员账号。

4. 打开微信小程序：

用微信开发者工具导入 `miniprogram` 目录。开发环境里已关闭 URL 校验，接口地址在 `miniprogram/app.js` 的 `apiBase`。

## 常用接口验证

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

管理员 Token 返回后可访问 `/api/admin/dashboard`。

## 配置说明

后端数据库配置在 `backend/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3307/wechat_shop
    username: root
    password: root
```

生产环境需要修改 `app.jwt-secret`，并将 `app.mock-wechat-login` 设为 `false`，同时配置 `app.wechat-app-id` 和 `app.wechat-app-secret`，后端会用 `wx.login` 的 code 调用微信 `jscode2session` 换取 openid。
