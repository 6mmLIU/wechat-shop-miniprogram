import { BarChart3, Boxes, ClipboardList, Image, LayoutGrid, MessageSquare, Package, Ticket, Users } from "lucide-react";

const items = [
  ["overview", "概览", BarChart3],
  ["products", "商品", Package],
  ["categories", "分类", LayoutGrid],
  ["orders", "订单", ClipboardList],
  ["users", "用户", Users],
  ["coupons", "优惠券", Ticket],
  ["reviews", "评价", MessageSquare],
  ["banners", "Banner", Image],
  ["inventory", "库存", Boxes]
];

export function Sidebar({ active, onChange }) {
  return (
    <aside className="sidebar">
      <div className="brand">
        <div className="brand-mark">
          <img src="/assets/wechat-shop-logo.png" alt="微信商城标识" />
        </div>
        <div>
          <strong>微信商城</strong>
          <span>Admin Console</span>
        </div>
      </div>
      <nav>
        {items.map(([key, label, Icon], index) => (
          <button
            key={key}
            className={active === key ? "active" : ""}
            aria-current={active === key ? "page" : undefined}
            style={{ "--nav-index": index }}
            onClick={() => onChange(key)}
          >
            <Icon size={18} />
            <span>{label}</span>
          </button>
        ))}
      </nav>
    </aside>
  );
}
