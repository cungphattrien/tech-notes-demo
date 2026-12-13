// Time the "month in Vietnam time" calculation for 10,000 expenses: a new formatter on every call versus reusing one formatter.
const OPTS = { timeZone: "Asia/Ho_Chi_Minh", month: "2-digit", year: "numeric" } as const;
const newEachTime = (d: Date) => new Intl.DateTimeFormat("en-GB", OPTS).format(d);
const FORMATTER = new Intl.DateTimeFormat("en-GB", OPTS);
const reuse = (d: Date) => FORMATTER.format(d);

const dates = Array.from({ length: 10_000 }, (_, i) => new Date(Date.UTC(2026, 10, 1) + i * 3_600_000));
for (const [name, fn] of [["new formatter every time", newEachTime], ["reuse one formatter", reuse]] as const) {
  fn(dates[0]);
  const startedAt = performance.now();
  for (const d of dates) fn(d);
  console.log(`${name}: ${(performance.now() - startedAt).toFixed(1)} ms for ${dates.length.toLocaleString("vi-VN")} entries`);
}
