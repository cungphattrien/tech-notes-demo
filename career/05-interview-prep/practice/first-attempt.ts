// The version Minh wrote the first time, in 20 timed minutes. Run: node practice/first-attempt.ts
type Expense = { date: string; amount: number };

function totalsByMonth(expenses: Expense[]) {
  const totals: Record<number, number> = {};
  for (const { date, amount } of expenses) {
    const month = new Date(date).getMonth() + 1; // takes only the month number
    totals[month] = (totals[month] ?? 0) + amount;
  }
  return totals;
}

// Two expenses in December of two different years, and one in January.
console.log(totalsByMonth([
  { date: "2025-12-31", amount: 10000 },
  { date: "2026-01-01", amount: 20000 },
  { date: "2026-12-05", amount: 30000 },
]));
