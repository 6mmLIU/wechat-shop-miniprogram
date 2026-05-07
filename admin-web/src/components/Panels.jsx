import { useMemo, useState } from "react";
import { AlertTriangle, CheckCircle2, PackageCheck, Plus, Truck } from "lucide-react";
import { Area, AreaChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis } from "recharts";
import { DataTable } from "./DataTable.jsx";
import { StatCard } from "./StatCard.jsx";

const orderStatus = ["待付款", "待发货", "待收货", "已完成", "已取消", "已退款"];

const trendData = [
  { date: "2024-04-01", orders: 222, sales: 150 },
  { date: "2024-04-02", orders: 97, sales: 180 },
  { date: "2024-04-03", orders: 167, sales: 120 },
  { date: "2024-04-04", orders: 242, sales: 260 },
  { date: "2024-04-05", orders: 373, sales: 290 },
  { date: "2024-04-06", orders: 301, sales: 340 },
  { date: "2024-04-07", orders: 245, sales: 180 },
  { date: "2024-04-08", orders: 409, sales: 320 },
  { date: "2024-04-09", orders: 59, sales: 110 },
  { date: "2024-04-10", orders: 261, sales: 190 },
  { date: "2024-04-11", orders: 327, sales: 350 },
  { date: "2024-04-12", orders: 292, sales: 210 },
  { date: "2024-04-13", orders: 342, sales: 380 },
  { date: "2024-04-14", orders: 137, sales: 220 },
  { date: "2024-04-15", orders: 120, sales: 170 },
  { date: "2024-04-16", orders: 138, sales: 190 },
  { date: "2024-04-17", orders: 446, sales: 360 },
  { date: "2024-04-18", orders: 364, sales: 410 },
  { date: "2024-04-19", orders: 243, sales: 180 },
  { date: "2024-04-20", orders: 89, sales: 150 },
  { date: "2024-04-21", orders: 137, sales: 200 },
  { date: "2024-04-22", orders: 224, sales: 170 },
  { date: "2024-04-23", orders: 138, sales: 230 },
  { date: "2024-04-24", orders: 387, sales: 290 },
  { date: "2024-04-25", orders: 215, sales: 250 },
  { date: "2024-04-26", orders: 75, sales: 130 },
  { date: "2024-04-27", orders: 383, sales: 420 },
  { date: "2024-04-28", orders: 122, sales: 180 },
  { date: "2024-04-29", orders: 315, sales: 240 },
  { date: "2024-04-30", orders: 454, sales: 380 },
  { date: "2024-05-01", orders: 165, sales: 220 },
  { date: "2024-05-02", orders: 293, sales: 310 },
  { date: "2024-05-03", orders: 247, sales: 190 },
  { date: "2024-05-04", orders: 385, sales: 420 },
  { date: "2024-05-05", orders: 481, sales: 390 },
  { date: "2024-05-06", orders: 498, sales: 520 },
  { date: "2024-05-07", orders: 388, sales: 300 },
  { date: "2024-05-08", orders: 149, sales: 210 },
  { date: "2024-05-09", orders: 227, sales: 180 },
  { date: "2024-05-10", orders: 293, sales: 330 },
  { date: "2024-05-11", orders: 335, sales: 270 },
  { date: "2024-05-12", orders: 197, sales: 240 },
  { date: "2024-05-13", orders: 197, sales: 160 },
  { date: "2024-05-14", orders: 448, sales: 490 },
  { date: "2024-05-15", orders: 473, sales: 380 },
  { date: "2024-05-16", orders: 338, sales: 400 },
  { date: "2024-05-17", orders: 499, sales: 420 },
  { date: "2024-05-18", orders: 315, sales: 350 },
  { date: "2024-05-19", orders: 235, sales: 180 },
  { date: "2024-05-20", orders: 177, sales: 230 },
  { date: "2024-05-21", orders: 82, sales: 140 },
  { date: "2024-05-22", orders: 81, sales: 120 },
  { date: "2024-05-23", orders: 252, sales: 290 },
  { date: "2024-05-24", orders: 294, sales: 220 },
  { date: "2024-05-25", orders: 201, sales: 250 },
  { date: "2024-05-26", orders: 213, sales: 170 },
  { date: "2024-05-27", orders: 420, sales: 460 },
  { date: "2024-05-28", orders: 233, sales: 190 },
  { date: "2024-05-29", orders: 78, sales: 130 },
  { date: "2024-05-30", orders: 340, sales: 280 },
  { date: "2024-05-31", orders: 178, sales: 230 },
  { date: "2024-06-01", orders: 178, sales: 200 },
  { date: "2024-06-02", orders: 470, sales: 410 },
  { date: "2024-06-03", orders: 103, sales: 160 },
  { date: "2024-06-04", orders: 439, sales: 380 },
  { date: "2024-06-05", orders: 88, sales: 140 },
  { date: "2024-06-06", orders: 294, sales: 250 },
  { date: "2024-06-07", orders: 323, sales: 370 },
  { date: "2024-06-08", orders: 385, sales: 320 },
  { date: "2024-06-09", orders: 438, sales: 480 },
  { date: "2024-06-10", orders: 155, sales: 200 },
  { date: "2024-06-11", orders: 92, sales: 150 },
  { date: "2024-06-12", orders: 492, sales: 420 },
  { date: "2024-06-13", orders: 81, sales: 130 },
  { date: "2024-06-14", orders: 426, sales: 380 },
  { date: "2024-06-15", orders: 307, sales: 350 },
  { date: "2024-06-16", orders: 371, sales: 310 },
  { date: "2024-06-17", orders: 475, sales: 520 },
  { date: "2024-06-18", orders: 107, sales: 170 },
  { date: "2024-06-19", orders: 341, sales: 290 },
  { date: "2024-06-20", orders: 408, sales: 450 },
  { date: "2024-06-21", orders: 169, sales: 210 },
  { date: "2024-06-22", orders: 317, sales: 270 },
  { date: "2024-06-23", orders: 480, sales: 530 },
  { date: "2024-06-24", orders: 132, sales: 180 },
  { date: "2024-06-25", orders: 141, sales: 190 },
  { date: "2024-06-26", orders: 434, sales: 380 },
  { date: "2024-06-27", orders: 448, sales: 490 },
  { date: "2024-06-28", orders: 149, sales: 200 },
  { date: "2024-06-29", orders: 103, sales: 160 },
  { date: "2024-06-30", orders: 446, sales: 400 }
];

const chartConfig = {
  orders: { label: "订单量", color: "var(--chart-orders)" },
  sales: { label: "销售额", color: "var(--chart-sales)" }
};

const timeRanges = [
  ["90d", "近 3 个月", 90],
  ["30d", "近 30 天", 30],
  ["7d", "近 7 天", 7]
];

function formatDate(value) {
  return new Date(value).toLocaleDateString("zh-CN", { month: "numeric", day: "numeric" });
}

function ChartTooltip({ active, payload, label }) {
  if (!active || !payload?.length) return null;
  const item = payload[0];
  return (
    <div className="chart-tooltip">
      <span>{formatDate(label)}</span>
      <strong>{item.value.toLocaleString()}</strong>
      <small>{item.name}</small>
    </div>
  );
}

export function StatusBadge({ value, tone = "green" }) {
  return <span className={`badge ${tone}`}>{value}</span>;
}

export function Overview({ dashboard, products, orders, apiOnline }) {
  const [timeRange, setTimeRange] = useState("90d");
  const lowStock = products.filter((item) => Number(item.stock) < 80);
  const filteredData = useMemo(() => {
    const range = timeRanges.find(([key]) => key === timeRange) ?? timeRanges[0];
    const referenceDate = new Date("2024-06-30");
    const startDate = new Date(referenceDate);
    startDate.setDate(startDate.getDate() - range[2]);
    return trendData.filter((item) => new Date(item.date) >= startDate);
  }, [timeRange]);

  return (
    <div className="stack">
      <div className="kpi-grid">
        <StatCard label="今日订单" value={dashboard.todayOrders} hint="含全部来源订单" />
        <StatCard label="今日销售额" value={`¥${Number(dashboard.todaySales || 0).toLocaleString()}`} hint="模拟支付后计入" />
        <StatCard label="待发货" value={dashboard.pendingShip} hint="需要管理员处理" />
        <StatCard label="系统状态" value={apiOnline ? "在线" : "演示模式"} hint={apiOnline ? "数据同步正常" : "当前使用演示数据"} />
      </div>

      <div className="overview-grid">
        <section className="panel wide chart-card">
          <div className="chart-card-head">
            <div className="chart-card-title">
              <h2>销售趋势</h2>
              <p>最近 3 个月订单与销售额</p>
            </div>
            <div className="range-tabs" role="tablist" aria-label="销售趋势时间范围">
              {timeRanges.map(([key, label]) => (
                <button key={key} type="button" role="tab" aria-selected={timeRange === key} data-active={timeRange === key} onClick={() => setTimeRange(key)}>
                  {label}
                </button>
              ))}
            </div>
          </div>
          <div className="area-chart" aria-label="销售趋势面积图">
            <ResponsiveContainer width="100%" height="100%">
              <AreaChart data={filteredData} margin={{ left: 12, right: 12, top: 12, bottom: 0 }}>
                <defs>
                  <linearGradient id="ordersFill" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="var(--chart-orders)" stopOpacity="0.3" />
                    <stop offset="95%" stopColor="var(--chart-orders)" stopOpacity="0.04" />
                  </linearGradient>
                  <linearGradient id="salesFill" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="var(--chart-sales)" stopOpacity="0.24" />
                    <stop offset="95%" stopColor="var(--chart-sales)" stopOpacity="0.03" />
                  </linearGradient>
                </defs>
                <CartesianGrid vertical={false} strokeDasharray="0" />
                <XAxis dataKey="date" tickLine={false} axisLine={false} tickMargin={8} minTickGap={32} tickFormatter={formatDate} />
                <Tooltip cursor={{ stroke: "var(--accent)", strokeOpacity: 0.16, strokeWidth: 2 }} content={<ChartTooltip />} />
                <Area
                  dataKey="sales"
                  name={chartConfig.sales.label}
                  type="natural"
                  fill="url(#salesFill)"
                  stroke={chartConfig.sales.color}
                  strokeWidth={2.2}
                  stackId="trend"
                  activeDot={{ r: 5, strokeWidth: 3, fill: "var(--surface)" }}
                  animationDuration={650}
                  animationEasing="ease-out"
                />
                <Area
                  dataKey="orders"
                  name={chartConfig.orders.label}
                  type="natural"
                  fill="url(#ordersFill)"
                  stroke={chartConfig.orders.color}
                  strokeWidth={2.4}
                  stackId="trend"
                  activeDot={{ r: 5, strokeWidth: 3, fill: "var(--surface)" }}
                  animationDuration={650}
                  animationEasing="ease-out"
                />
              </AreaChart>
            </ResponsiveContainer>
            <div className="chart-legend" aria-hidden="true">
              {Object.entries(chartConfig).map(([key, item]) => (
                <span key={key} style={{ "--legend-color": item.color }}>
                  {item.label}
                </span>
              ))}
            </div>
          </div>
        </section>

        <section className="panel">
          <div className="panel-head">
            <div>
              <h2>库存预警</h2>
              <p>低于 80 件的商品</p>
            </div>
            <AlertTriangle size={20} />
          </div>
          <div className="stock-list">
            {lowStock.length === 0 ? (
              <div className="empty-inline">暂无低库存商品</div>
            ) : lowStock.map((item) => (
              <div key={item.id} className="stock-row">
                <span>{item.name}</span>
                <strong>{item.stock}</strong>
              </div>
            ))}
          </div>
        </section>
      </div>

      <section className="panel">
        <div className="panel-head">
          <div>
            <h2>待处理订单</h2>
            <p>管理员发货前的关键队列</p>
          </div>
          <PackageCheck size={20} />
        </div>
        <DataTable
          columns={[
            { key: "orderNo", label: "订单号" },
            { key: "receiverName", label: "收件人" },
            { key: "payAmount", label: "金额", render: (row) => `¥${row.payAmount}` },
            { key: "status", label: "状态", render: (row) => <StatusBadge value={orderStatus[row.status]} tone={row.status === 1 ? "amber" : "green"} /> }
          ]}
          rows={orders.slice(0, 5)}
        />
      </section>
    </div>
  );
}

export function ProductsPanel({ products, onToggleStatus, onCreateProduct }) {
  return (
    <section className="panel">
      <div className="panel-head">
        <div>
          <h2>商品管理</h2>
          <p>商品上下架、库存与推荐状态</p>
        </div>
        <button className="primary-action" onClick={onCreateProduct}><Plus size={16} />新增演示商品</button>
      </div>
      <DataTable
        rows={products}
        columns={[
          { key: "name", label: "商品" },
          { key: "categoryName", label: "分类" },
          { key: "price", label: "售价", render: (row) => `¥${row.price}` },
          { key: "stock", label: "库存" },
          { key: "sales", label: "销量" },
          { key: "status", label: "状态", render: (row) => <StatusBadge value={row.status === 1 ? "上架" : "下架"} tone={row.status === 1 ? "green" : "gray"} /> },
          { key: "actions", label: "操作", render: (row) => <button className="text-action" onClick={() => onToggleStatus(row)}>{row.status === 1 ? "下架" : "上架"}</button> }
        ]}
      />
    </section>
  );
}

export function OrdersPanel({ orders, onShip }) {
  return (
    <section className="panel">
      <div className="panel-head">
        <div>
          <h2>订单管理</h2>
          <p>查看订单状态并对待发货订单填写物流单号</p>
        </div>
        <Truck size={20} />
      </div>
      <DataTable
        rows={orders}
        columns={[
          { key: "orderNo", label: "订单号" },
          { key: "receiverName", label: "收件人" },
          { key: "receiverPhone", label: "手机号" },
          { key: "payAmount", label: "实付", render: (row) => `¥${row.payAmount}` },
          { key: "status", label: "状态", render: (row) => <StatusBadge value={orderStatus[row.status]} tone={row.status === 1 ? "amber" : "green"} /> },
          { key: "actions", label: "操作", render: (row) => row.status === 1 ? <button className="text-action" onClick={() => onShip(row)}>发货</button> : <span className="muted-text">无</span> }
        ]}
      />
    </section>
  );
}

export function UsersPanel({ users, onSetStatus }) {
  return (
    <section className="panel">
      <div className="panel-head">
        <div>
          <h2>用户管理</h2>
          <p>查看用户状态，必要时禁用异常账号</p>
        </div>
      </div>
      <DataTable
        rows={users}
        columns={[
          { key: "nickname", label: "昵称" },
          { key: "phone", label: "手机号" },
          { key: "role", label: "角色", render: (row) => row.role === 1 ? "管理员" : "普通用户" },
          { key: "status", label: "状态", render: (row) => <StatusBadge value={row.status === 1 ? "正常" : "禁用"} tone={row.status === 1 ? "green" : "gray"} /> },
          { key: "actions", label: "操作", render: (row) => <button className="text-action" onClick={() => onSetStatus(row)}>{row.status === 1 ? "禁用" : "启用"}</button> }
        ]}
      />
    </section>
  );
}

export function CouponsPanel({ coupons, onCreateCoupon }) {
  return (
    <section className="panel">
      <div className="panel-head">
        <div>
          <h2>优惠券管理</h2>
          <p>满减券、折扣券与库存控制</p>
        </div>
        <button className="primary-action" onClick={onCreateCoupon}><Plus size={16} />创建满减券</button>
      </div>
      <DataTable
        rows={coupons}
        columns={[
          { key: "name", label: "名称" },
          { key: "type", label: "类型", render: (row) => row.type === 2 ? "折扣券" : "满减券" },
          { key: "value", label: "优惠", render: (row) => row.type === 2 ? `${Number(row.value) * 10}折` : `¥${row.value}` },
          { key: "minAmount", label: "门槛", render: (row) => `¥${row.minAmount}` },
          { key: "remainCount", label: "剩余" },
          { key: "status", label: "状态", render: (row) => <StatusBadge value={row.status === 1 ? "启用" : "停用"} tone={row.status === 1 ? "green" : "gray"} /> }
        ]}
      />
    </section>
  );
}

export function GenericPanel({ title, description, rows, columns }) {
  return (
    <section className="panel">
      <div className="panel-head">
        <div>
          <h2>{title}</h2>
          <p>{description}</p>
        </div>
        <CheckCircle2 size={20} />
      </div>
      <DataTable rows={rows} columns={columns} />
    </section>
  );
}
