// The code under review: the total spending in one month for the expense-book app.
// This is the "pull request" to review. It runs and looks reasonable, but has a real bug (see check-review-comments.ts).
export type Entry = { at: string; amount: number; note: string };

// month has the form "2026-12". Returns the total amount of the expenses that fall in that month.
export function totalByMonth(entries: Entry[], month: string): number {
  entries.sort((a, b) => a.at.localeCompare(b.at));
  let total = 0;
  for (const entry of entries) {
    const dates = new Date(entry.at);
    const key = `${dates.getFullYear()}-${String(dates.getMonth() + 1).padStart(2, "0")}`;
    if (key === month) total += entry.amount;
  }
  return total;
}
