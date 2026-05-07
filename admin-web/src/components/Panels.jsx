import { useMemo, useState } from "react";
import { AlertTriangle, CheckCircle2, PackageCheck, Plus, Truck } from "lucide-react";
import { Area, AreaChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis } from "recharts";
import { DataTable } from "./DataTable.jsx";
import { StatCard } from "./StatCard.jsx";

const orderStatus = ["待付款", "待发货", "待收货", "已完成", "已取消", "已退款"];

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
  return parseDate(value).toLocaleDateString("zh-CN", { month: "numeric", day: "numeric" });
}

function parseDate(value) {
  return new Date(`${value}T00:00:00`);
}

function normalizeTrendData(data = []) {
  return data.map((item) => ({
    date: item.date,
    orders: Number(item.orders || 0),
    sales: Number(item.sales || 0)
  }));
}

function ChartTooltip({ active, payload, label }) {
  if (!active || !payload?.length) return null;
  return (
    <div className="chart-tooltip">
      <span>{formatDate(label)}</span>
      {payload.map((item) => (
        <small key={item.dataKey}>
          {item.name}: {Number(item.value || 0).toLocaleString()}
        </small>
      ))}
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
    const trendData = normalizeTrendData(dashboard.salesTrend);
    if (trendData.length === 0) return [];
    const range = timeRanges.find(([key]) => key === timeRange) ?? timeRanges[0];
    const referenceDate = parseDate(trendData[trendData.length - 1].date);
    const startDate = new Date(referenceDate);
    startDate.setDate(startDate.getDate() - range[2] + 1);
    return trendData.filter((item) => parseDate(item.date) >= startDate);
  }, [dashboard.salesTrend, timeRange]);
  const hasTrendData = filteredData.length > 0;

  return (
    <div className="stack">
      <div className="kpi-grid">
        <StatCard label="今日订单" value={dashboard.todayOrders} hint="含全部来源订单" />
        <StatCard label="今日销售额" value={`¥${Number(dashboard.todaySales || 0).toLocaleString()}`} hint="已付款订单计入" />
        <StatCard label="待发货" value={dashboard.pendingShip} hint="需要管理员处理" />
        <StatCard label="系统状态" value={apiOnline ? "在线" : "连接失败"} hint={apiOnline ? "数据同步正常" : "请检查后端服务"} />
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
            {hasTrendData ? (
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
            ) : (
              <div className="empty-inline">暂无订单趋势数据</div>
            )}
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
        <button className="primary-action" onClick={onCreateProduct}><Plus size={16} />新增商品</button>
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
