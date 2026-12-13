// Approach 2: workflow — fixed steps written in advance by the developer: classify → handle by branch.
// Here we assume the classify step is always right (the best case; in practice an LLM is often used for this step).
import { messages, type Intent } from "./messages.ts";
import { FAQ, itemPrice, MENU, findOrderByPhone, getOrder } from "./shop.ts";

export function workflow(text: string, intent: Intent): string {
  switch (intent) {
    case "opening-hours":
      return FAQ.openingHours;
    case "shipping-fee":
      return FAQ.shippingFee;
    case "item-price": {
      const item = Object.keys(MENU).find((name) => text.toLowerCase().includes(name));
      return item ? itemPrice(item) : "Bạn muốn hỏi giá món nào ạ?";
    }
    case "track-order": {
      const id = text.match(/\b(\d{4})\b/)?.[1];
      if (id) return getOrder(Number(id));
      const phone = text.match(/\b0\d{9}\b/)?.[0];
      const order = phone ? findOrderByPhone(phone) : undefined;
      return order ? getOrder(order.id) : "Bạn cho Mộc xin mã đơn hoặc số điện thoại nhé.";
    }
    default:
      return "Mộc cảm ơn bạn! Bạn cần gì cứ nhắn nhé.";
  }
}

for (const message of messages) {
  console.log(`Customer: ${message.text}\nMộc:      ${workflow(message.text, message.intent)}\n`);
}

// A message that fits none of the branches written in advance:
const hard = "Đơn của em sđt 0901000001 giao chưa, nếu chưa thì thêm 1 bánh mì trứng nhé";
console.log(`Customer: ${hard}\nMộc:      ${workflow(hard, "track-order")}`);
console.log("          (answers only the first half — the 'track-order' branch does not know how to add items)");
