// The version fixed according to the confirmed comments: the month is always computed in Vietnam time, the caller's array is not changed (and the redundant sort is removed),
// and a badly formatted month raises a clear error instead of silently returning 0.
import type { Entry } from "./monthly-total.ts";

const MONTH_FORMAT = /^\d{4}-(0[1-9]|1[0-2])$/;
// The "sv-SE" locale is only there to get the form "2026-12"; the time zone is what decides the result.
const vnMonthFormat = new Intl.DateTimeFormat("sv-SE", { timeZone: "Asia/Ho_Chi_Minh", year: "numeric", month: "2-digit" });

export function totalByMonth(entries: readonly Entry[], month: string): number {
  if (!MONTH_FORMAT.test(month)) throw new RangeError(`Month must have the form YYYY-MM, got "${month}"`);
  let total = 0;
  for (const entry of entries) {
    if (vnMonthFormat.format(new Date(entry.at)) === month) total += entry.amount;
  }
  return total;
}
