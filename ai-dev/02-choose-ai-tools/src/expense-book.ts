// Handle one message following SPEC.md: record an expense, or answer the /tong command.
// Data is kept in memory for now; later episodes store it in a database.
import { parseExpense } from "./parse-expense.ts";

export type Entry = { note: string; amount: number; at: Date };

const VN_TIME = "Asia/Ho_Chi_Minh";
const HELP_TEXT = 'Sorry, I did not understand. Send something like "cà phê 35k" to record an expense, or /tong to see this month\'s total.';

// Month/year in Vietnam time, even when the server runs in UTC.
function monthVN(date: Date): string {
  const parts = new Intl.DateTimeFormat("en-GB", { timeZone: VN_TIME, month: "2-digit", year: "numeric" }).formatToParts(date);
  const month = parts.find((p) => p.type === "month")!.value;
  const year = parts.find((p) => p.type === "year")!.value;
  return `${month}/${year}`;
}

const vnd = (n: number) => `${n.toLocaleString("vi-VN")}đ`;

export function monthTotal(entries: Entry[], now: Date): string {
  const month = monthVN(now);
  const inMonth = entries.filter((entry) => monthVN(entry.at) === month);
  if (inMonth.length === 0) return `No expenses in month ${month} yet.`;
  const total = inMonth.reduce((sum, entry) => sum + entry.amount, 0);
  return `Month ${month}: total ${vnd(total)}, entries: ${inMonth.length}`;
}

export function handleMessage(text: string, now: Date, entries: Entry[]): string {
  if (text.trim().toLowerCase() === "/tong") return monthTotal(entries, now);

  const expense = parseExpense(text);
  if (!expense) return HELP_TEXT;
  entries.push({ ...expense, at: now });
  return `Saved: ${expense.note}, ${vnd(expense.amount)}`;
}
