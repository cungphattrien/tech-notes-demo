import { MENU } from "./shop-info.ts";

export type Order = {
  orderId: string;
  phoneNumber: string;
  items: string[];
  status: "đang pha chế" | "đang giao" | "đã giao";
  placedAt: string;
};

const INITIAL_ORDER: Order[] = [
  { orderId: "1041", phoneNumber: "0901000001", items: ["cà phê sữa", "bánh mì trứng"], status: "đang pha chế", placedAt: "hôm nay 8:12" },
  { orderId: "1042", phoneNumber: "0901000002", items: ["bạc xỉu"], status: "đang giao", placedAt: "hôm nay 9:40" },
];

let ORDERS: Order[] = structuredClone(INITIAL_ORDER);

// Put the data back as it was at the start, so trial runs do not affect each other.
export function resetOrders(): void {
  ORDERS = structuredClone(INITIAL_ORDER);
}

export function findOrderById(orderId: string): Order | undefined {
  return ORDERS.find((order) => order.orderId === orderId);
}

export function findOrderByPhone(phoneNumber: string): Order | undefined {
  return ORDERS.find((order) => order.phoneNumber === phoneNumber);
}

// Add items to an order. Only allowed while the order is still being brewed: an order that is already on the road cannot be changed.
export function addItem(orderId: string, item: string, quantity: number): { ok: true; order: Order } | { ok: false; reason: string } {
  const order = findOrderById(orderId);
  if (!order) return { ok: false, reason: `Không có đơn ${orderId}.` };
  if (!(item in MENU)) return { ok: false, reason: `Quán không bán "${item}".` };
  if (order.status !== "đang pha chế") return { ok: false, reason: `Đơn ${orderId} ${order.status}, không thêm món được nữa.` };
  for (let i = 0; i < quantity; i++) order.items.push(item);
  return { ok: true, order };
}
