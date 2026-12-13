// Handle one message following SPEC.md (v1.2): record an expense, or answer a command.
// Data is kept in memory for now; later episodes store it in a database.
import { parseExpense } from "./parse-expense.ts";

// messageId: the id of the Telegram message that created the expense, to find it again when the user edits that message.
export type Entry = { note: string; amount: number; at: Date; messageId?: number };

const HELP_TEXT = 'Sorry, I did not understand. Send something like "cà phê 35k" to record an expense, or /tong to see this month\'s total.';

// Create it ONCE and reuse it: creating a new Intl.DateTimeFormat on every call is dozens of times slower (see measure-speed.ts).
// "en-GB" because it returns exactly "12/2026"; "vi-VN" returns "tháng 12, 2026".
const VN_MONTH = new Intl.DateTimeFormat("en-GB", { timeZone: "Asia/Ho_Chi_Minh", month: "2-digit", year: "numeric" });

// Month/year in Vietnam time, even when the server runs in UTC.
function monthVN(date: Date): string {
  const parts = VN_MONTH.formatToParts(date);
  const month = parts.find((p) => p.type === "month")?.value;
  const year = parts.find((p) => p.type === "year")?.value;
  if (!month || !year) throw new Error(`Could not extract month/year from ${date.toISOString()}`);
  return `${month}/${year}`;
}

export const vnd = (n: number) => `${n.toLocaleString("vi-VN")}đ`;

export function monthTotal(entries: Entry[], now: Date): string {
  const month = monthVN(now);
  const inMonth = entries.filter((entry) => monthVN(entry.at) === month);
  if (inMonth.length === 0) return `No expenses in month ${month} yet.`;
  const total = inMonth.reduce((sum, entry) => sum + entry.amount, 0);
  return `Month ${month}: total ${vnd(total)}, entries: ${inMonth.length}`;
}

export function handleMessage(text: string, now: Date, entries: Entry[]): string {
  const message = text.trim().normalize("NFC");
  // A message starting with "/" is a command, never an expense (spec v1.2).
  if (message.startsWith("/")) {
    const command = message.toLowerCase();
    if (command === "/tong" || command === "/tổng") return monthTotal(entries, now);
    return `I do not have the command ${message.split(/\s/)[0]}. Send /tong to see this month's total.`;
  }

  const expense = parseExpense(message);
  if (!expense) return HELP_TEXT;
  entries.push({ ...expense, at: now });
  return `Saved: ${expense.note}, ${vnd(expense.amount)}`;
}
