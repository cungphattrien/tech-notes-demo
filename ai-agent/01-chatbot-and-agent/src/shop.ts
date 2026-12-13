// Illustrative data of the Mộc shop and the "tools" that the chatbot / workflow / agent share.

export type OrderStatus = "brewing" | "delivering" | "delivered";
export type Order = {
  id: number;
  phone: string;
  items: string[];
  status: OrderStatus;
  createdAt: string;
};

export const MENU: Record<string, number> = {
  "cà phê đen": 25000,
  "cà phê sữa": 29000,
  "bạc xỉu": 32000,
  "cà phê muối": 35000,
  "bánh mì trứng": 25000,
};

export const FAQ = {
  openingHours: "Mộc mở cửa từ 6:30 đến 22:00 mỗi ngày.",
  shippingFee: "Mộc giao trong bán kính 5 km, phí 15.000đ; đơn từ 150.000đ được miễn phí.",
};

const orders: Order[] = [
  { id: 1041, phone: "0901000001", items: ["cà phê sữa", "bánh mì trứng"], status: "brewing", createdAt: "hôm nay 8:12" },
  { id: 1042, phone: "0901000002", items: ["bạc xỉu"], status: "delivering", createdAt: "hôm nay 9:40" },
];

const STATUS_TEXT: Record<OrderStatus, string> = {
  "brewing": "đang pha chế",
  "delivering": "đang giao",
  "delivered": "đã giao",
};

// --- Tools ---------------------------------------------------------------

export function findOrderByPhone(phone: string): Order | undefined {
  return orders.find((order) => order.phone === phone);
}

export function getOrder(id: number): string {
  const order = orders.find((item) => item.id === id);
  if (!order) return `Không có đơn ${id}.`;
  return `Đơn ${order.id} (${order.items.join(", ")}) đặt lúc ${order.createdAt}: ${STATUS_TEXT[order.status]}.`;
}

export function addItem(id: number, item: string): string {
  const order = orders.find((entry) => entry.id === id);
  if (!order) return `Không có đơn ${id}.`;
  if (order.status !== "brewing") return `Đơn ${id} đã ${STATUS_TEXT[order.status]}, không thêm món được.`;
  if (!(item in MENU)) return `Menu không có "${item}".`;
  order.items.push(item);
  return `Đã thêm ${item} vào đơn ${id}.`;
}

export function itemPrice(item: string): string {
  const price = MENU[item];
  return price ? `${item}: ${price.toLocaleString("vi-VN")}đ` : `Menu không có "${item}".`;
}
