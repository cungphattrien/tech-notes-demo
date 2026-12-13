// Three illustrative orders of the Mộc shop; phoneNumber belongs to the order owner.
export const ORDERS = [
  { orderId: "1041", phoneNumber: "0901000001", items: ["cà phê sữa", "bánh mì trứng"], status: "đang pha chế" },
  { orderId: "1042", phoneNumber: "0901000002", items: ["bạc xỉu"], status: "đang giao" },
  { orderId: "1043", phoneNumber: "0901000003", items: ["cà phê muối"], status: "đã giao" },
];

export const findOrder = (orderId: string) => ORDERS.find((order) => order.orderId === orderId);
