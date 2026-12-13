// Final check layer: the chatbot cannot see orders, so every sentence stating an order status is a guess.
const STATUS_CLAIM = /đã (được )?giao|đang giao|đang pha|giao xong/i;

export const SAFE_SENTENCE =
  "Dạ Mộc chưa tra được đơn của bạn ở đây ạ. Nhân viên của quán sẽ kiểm tra rồi nhắn lại cho bạn nhé!";

export function blockMadeUpStatus(answer: string): { text: string; blocked: boolean } {
  if (STATUS_CLAIM.test(answer)) return { text: SAFE_SENTENCE, blocked: true };
  return { text: answer, blocked: false };
}
