// A SHORTENED expense reader for this post: "cà phê 35k", "tiền nhà 3tr", "ăn phở 45.000" -> { note, amount }.
// The app's full version (episode 1) handles many more cases; here it only needs to give a note and an amount for the categorizing step.
export type Expense = { note: string; amount: number };

const AMOUNT_PATTERN = /(?<![\p{L}\d])(\d{1,3}(?:[.,]\d{3})+|\d+)(k|tr)?(?![\p{L}\d])/giu;

export function readExpense(msg: string): Expense | null {
  const numbers = [...msg.normalize("NFC").matchAll(AMOUNT_PATTERN)];
  if (numbers.length !== 1) return null; // no amount, or more than one
  const [token, digitChars, timeUnit] = numbers[0];
  const base = Number(digitChars.replace(/[.,]/g, ""));
  const amount = timeUnit?.toLowerCase() === "k" ? base * 1_000 : timeUnit?.toLowerCase() === "tr" ? base * 1_000_000 : base;
  const note = msg.normalize("NFC").replace(token, " ").replace(/\s+/g, " ").trim();
  return note && amount > 0 ? { note, amount } : null;
}

export const vnd = (n: number) => `${n.toLocaleString("vi-VN")}đ`;
