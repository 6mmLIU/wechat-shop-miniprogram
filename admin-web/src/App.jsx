import React, { useEffect, useMemo, useState } from "react";
import { Search, Wifi, WifiOff } from "lucide-react";
import { createRoot } from "react-dom/client";
import { Sidebar } from "./components/Sidebar.jsx";
import { CouponsPanel, GenericPanel, OrdersPanel, Overview, ProductsPanel, StatusBadge, UsersPanel } from "./components/Panels.jsx";
import { fallbackCoupons, fallbackDashboard, fallbackOrders, fallbackProducts, fallbackUsers } from "./data/fallback.js";
import { api, clearAdminSession } from "./services/api.js";
import "./styles/admin.css";

function App() {
  const [active, setActive] = useState("overview");
  const [apiOnline, setApiOnline] = useState(false);
  const [loading, setLoading] = useState(true);
  const [dashboard, setDashboard] = useState(fallbackDashboard);
  const [products, setProducts] = useState(fallbackProducts);
  const [orders, setOrders] = useState(fallbackOrders);
  const [users, setUsers] = useState(fallbackUsers);
  const [coupons, setCoupons] = useState(fallbackCoupons);
  const [reviews, setReviews] = useState([]);
  const [banners, setBanners] = useState([]);
  const [categories, setCategories] = useState([]);

  async function load() {
    setLoading(true);
    try {
      const [dashboardData, productData, orderData, userData, couponData, reviewData, bannerData, categoryData] = await Promise.all([
        api("/admin/dashboard"),
        api("/admin/product/list?pageSize=50"),
        api("/admin/order/list?pageSize=50"),
        api("/admin/user/list?pageSize=50"),
        api("/admin/coupon/list?pageSize=50"),
        api("/admin/review/list?pageSize=50"),
        api("/admin/banner/list?pageSize=50"),
        api("/admin/category/list")
      ]);
      setDashboard(dashboardData);
      setProducts(productData.records);
      setOrders(orderData.records);
      setUsers(userData.records);
      setCoupons(couponData.records);
      setReviews(reviewData.records);
      setBanners(bannerData.records);
      setCategories(categoryData);
      setApiOnline(true);
    } catch (error) {
      setApiOnline(false);
      setDashboard(fallbackDashboard);
      setProducts(fallbackProducts);
      setOrders(fallbackOrders);
      setUsers(fallbackUsers);
      setCoupons(fallbackCoupons);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    load();
  }, []);

  const currentTitle = useMemo(() => ({
    overview: "运营概览",
    products: "商品管理",
    categories: "分类管理",
    orders: "订单管理",
    users: "用户管理",
    coupons: "优惠券管理",
    reviews: "评价管理",
    banners: "Banner 管理",
    inventory: "库存监控"
  }[active]), [active]);

  async function toggleProductStatus(row) {
    if (!apiOnline) return;
    await api(`/admin/product/${row.id}/status?status=${row.status === 1 ? 0 : 1}`, { method: "PUT" });
    load();
  }

  async function createProduct() {
    if (!apiOnline) return;
    await api("/admin/product", {
      method: "POST",
      body: {
        categoryId: categories[0]?.id || 1,
        name: `新商品 ${Date.now().toString().slice(-4)}`,
        price: 199,
        originalPrice: 259,
        stock: 100,
        mainImage: "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=800&h=800&fit=crop",
        description: "后台快速创建的演示商品。",
        status: 1,
        isRecommend: 0
      }
    });
    load();
  }

  async function shipOrder(row) {
    if (!apiOnline) return;
    const trackingNumber = window.prompt("请输入物流单号", `YT${Date.now().toString().slice(-10)}`);
    if (!trackingNumber) return;
    await api(`/admin/order/${row.id}/ship`, { method: "POST", body: { trackingNumber, logisticsCompany: "圆通速递" } });
    load();
  }

  async function setUserStatus(row) {
    if (!apiOnline) return;
    await api(`/admin/user/${row.id}/status?status=${row.status === 1 ? 0 : 1}`, { method: "PUT" });
    load();
  }

  async function createCoupon() {
    if (!apiOnline) return;
    const now = new Date();
    const end = new Date(now.getTime() + 30 * 24 * 60 * 60 * 1000);
    await api("/admin/coupon", {
      method: "POST",
      body: {
        name: "后台新建满减券",
        type: 1,
        value: 20,
        minAmount: 199,
        totalCount: 100,
        remainCount: 100,
        perLimit: 1,
        startTime: now.toISOString().slice(0, 19),
        endTime: end.toISOString().slice(0, 19),
        status: 1
      }
    });
    load();
  }

  function logout() {
    clearAdminSession();
    load();
  }

  return (
    <div className="admin-shell">
      <Sidebar active={active} onChange={setActive} />
      <main className="main">
        <header className="topbar">
          <div>
            <h1>{currentTitle}</h1>
            <p>独立后台管理端，覆盖商品、订单、用户、优惠券、评价和广告位。</p>
          </div>
          <div className="top-actions">
            <div className="searchbox"><Search size={17} /><span>搜索订单、商品、手机号</span></div>
            <div className={`connection ${apiOnline ? "online" : "offline"}`}>
              {apiOnline ? <Wifi size={17} /> : <WifiOff size={17} />}
              {apiOnline ? "API 已连接" : "演示数据"}
            </div>
            <button className="secondary-action" onClick={logout}>重新登录</button>
          </div>
        </header>

        {loading ? <div className="loading">正在同步后台数据...</div> : null}

        {active === "overview" && <Overview dashboard={dashboard} products={products} orders={orders} apiOnline={apiOnline} />}
        {active === "products" && <ProductsPanel products={products} onToggleStatus={toggleProductStatus} onCreateProduct={createProduct} />}
        {active === "orders" && <OrdersPanel orders={orders} onShip={shipOrder} />}
        {active === "users" && <UsersPanel users={users} onSetStatus={setUserStatus} />}
        {active === "coupons" && <CouponsPanel coupons={coupons} onCreateCoupon={createCoupon} />}
        {active === "categories" && (
          <GenericPanel
            title="分类管理"
            description="两级分类结构，支持小程序分类页筛选"
            rows={categories}
            columns={[
              { key: "id", label: "ID" },
              { key: "name", label: "分类名称" },
              { key: "parentId", label: "父级ID" },
              { key: "sortOrder", label: "排序" }
            ]}
          />
        )}
        {active === "reviews" && (
          <GenericPanel
            title="评价管理"
            description="查看用户评价并删除违规内容"
            rows={reviews}
            columns={[
              { key: "nickname", label: "用户" },
              { key: "rating", label: "评分" },
              { key: "content", label: "内容" },
              { key: "createdAt", label: "时间" }
            ]}
          />
        )}
        {active === "banners" && (
          <GenericPanel
            title="Banner 管理"
            description="首页广告位和跳转配置"
            rows={banners}
            columns={[
              { key: "title", label: "标题" },
              { key: "linkType", label: "跳转类型" },
              { key: "linkId", label: "目标ID" },
              { key: "status", label: "状态", render: (row) => <StatusBadge value={row.status === 1 ? "启用" : "停用"} /> }
            ]}
          />
        )}
        {active === "inventory" && (
          <GenericPanel
            title="库存监控"
            description="按库存升序查看补货优先级"
            rows={[...products].sort((a, b) => Number(a.stock) - Number(b.stock))}
            columns={[
              { key: "name", label: "商品" },
              { key: "categoryName", label: "分类" },
              { key: "stock", label: "库存", render: (row) => <StatusBadge value={row.stock} tone={row.stock < 80 ? "amber" : "green"} /> },
              { key: "sales", label: "销量" }
            ]}
          />
        )}
      </main>
    </div>
  );
}

createRoot(document.getElementById("root")).render(<App />);
