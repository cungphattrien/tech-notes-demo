// Sample messages (illustrative) with the correct intent, to score each approach.

export type Intent = "opening-hours" | "shipping-fee" | "item-price" | "track-order" | "other";

export const messages: { text: string; intent: Intent }[] = [
  { text: "Quán mở cửa mấy giờ vậy ạ?", intent: "opening-hours" },
  { text: "co ship qua quan 7 ko shop", intent: "shipping-fee" },
  { text: "Giá cà phê muối bao nhiêu?", intent: "item-price" },
  { text: "Bạc xỉu bao nhiêu tiền 1 ly vậy", intent: "item-price" },
  { text: "Đơn 1041 của em giao chưa ạ?", intent: "track-order" },
  { text: "Mấy giờ thì đơn 1042 tới nơi?", intent: "track-order" },
  { text: "Sáng nay em đặt mà chưa thấy ai gọi, sđt 0901000001", intent: "track-order" },
  { text: "Cảm ơn quán, cà phê ngon lắm!", intent: "other" },
];
