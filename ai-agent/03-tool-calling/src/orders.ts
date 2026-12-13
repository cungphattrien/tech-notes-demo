// Orders of the Mộc shop (illustrative), same as the data in episode 1.
// In real life the two functions below would read a database; here they read an array to keep it easy to run.
export type Order = {
  orderId: string;
  phoneNumber: string;
  items: string[];
  status: "đang pha chế" | "đang giao" | "đã giao";
  placedAt: string;
};

const ORDERS: Order[] = [
  { orderId: "1041", phoneNumber: "0901000001", items: ["cà phê sữa", "bánh mì trứng"], status: "đang pha chế", placedAt: "hôm nay 8:12" },
  { orderId: "1042", phoneNumber: "0901000002", items: ["bạc xỉu"], status: "đang giao", placedAt: "hôm nay 9:40" },
];

export function findOrderById(orderId: string): Order | undefined {
  return ORDERS.find((order) => order.orderId === orderId);
}

export function findOrderByPhone(phoneNumber: string): Order | undefined {
  return ORDERS.find((order) => order.phoneNumber === phoneNumber);
}
