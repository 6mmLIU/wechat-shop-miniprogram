export const fallbackDashboard = {
  todayOrders: 128,
  todaySales: 43892.5,
  pendingShip: 24
};

export const fallbackProducts = [
  { id: 1, name: "Aurora X1 智能手机", categoryName: "手机", price: 2999, stock: 120, sales: 432, status: 1, isRecommend: 1 },
  { id: 2, name: "NexBook Air 14 轻薄本", categoryName: "笔记本电脑", price: 5299, stock: 64, sales: 188, status: 1, isRecommend: 1 },
  { id: 3, name: "Stride Pro 缓震跑鞋", categoryName: "运动鞋", price: 399, stock: 220, sales: 758, status: 1, isRecommend: 1 },
  { id: 4, name: "模块化桌面收纳盒", categoryName: "收纳用品", price: 89, stock: 300, sales: 96, status: 1, isRecommend: 0 }
];

export const fallbackOrders = [
  { id: 101, orderNo: "20260507212000123", receiverName: "李同学", receiverPhone: "13800000000", payAmount: 2999, status: 1, items: [{ productName: "Aurora X1 智能手机", quantity: 1 }] },
  { id: 102, orderNo: "20260507211800456", receiverName: "陈老师", receiverPhone: "13900000000", payAmount: 409, status: 2, items: [{ productName: "Stride Pro 缓震跑鞋", quantity: 1 }] }
];

export const fallbackUsers = [
  { id: 1, nickname: "系统管理员", phone: "13800000000", role: 1, status: 1, createdAt: "2026-05-07 21:00:00" },
  { id: 2, nickname: "演示用户", phone: "13900000000", role: 0, status: 1, createdAt: "2026-05-07 21:01:00" }
];

export const fallbackCoupons = [
  { id: 1, name: "满 299 减 30", type: 1, value: 30, minAmount: 299, remainCount: 1000, status: 1 },
  { id: 2, name: "全场 95 折", type: 2, value: 0.95, minAmount: 0, remainCount: 500, status: 1 }
];
