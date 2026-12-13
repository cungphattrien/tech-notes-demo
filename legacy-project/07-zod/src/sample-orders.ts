import type { Order } from "./orders.ts";

// Two orders to try the server with: one from the website, one counter order without customer information.
export const SAMPLE_ORDERS: Order[] = [
  {
    id: 1041,
    createdAt: "2026-11-03T08:12:00+07:00",
    source: "web",
    customer: { name: "Nguyễn An", phone: "0901000001" },
    items: [
      { name: "Cà phê sữa", price: 29000, quantity: 2 },
      { name: "Bánh mì trứng", price: 25000, quantity: 1 },
    ],
  },
  {
    id: 1043,
    createdAt: "2026-11-03T10:05:00+07:00",
    source: "legacy-pos",
    items: [{ name: "Cà phê đen", price: 25000, quantity: 1 }],
  },
];
