// 20-minute exercise: given a list of expenses, return the total of each month, newest month first.
// Minh made this exercise up because it is close to the product of company A (an expense tracking app).
export type Expense = { date: string; amount: number }; // date looks like "2026-11-03"

export function totalsByMonth(expenses: Expense[]): { month: string; total: number }[] {
  const totals = new Map<string, number>();
  for (const { date, amount } of expenses) {
    const month = date.slice(0, 7); // "2026-11-03" → "2026-11"
    totals.set(month, (totals.get(month) ?? 0) + amount);
  }
  // A "YYYY-MM" string compared as text is also in time order, so sorting the strings is enough.
  return [...totals].map(([month, total]) => ({ month, total })).sort((a, b) => b.month.localeCompare(a.month));
}
