// The pure functions of view counting, with the same idea as src/lib/views.ts of the Tech Notes blog (the demo drops the Next.js-specific part).

export const SECONDS_BEFORE_COUNTING = 5; // a reader must stay on the page at least this many seconds before a view is counted

const SLUG = /^[a-z0-9]+(?:-[a-z0-9]+)*$/;
export const isPostSlug = (value: unknown): value is string => typeof value === "string" && value.length <= 120 && SLUG.test(value);

/** Whether to count a view for this browser: only on a real page, not an automated browser, and not yet counted in this session. */
export function shouldCountView({ enabled, webdriver, alreadyCounted }: { enabled: boolean; webdriver: boolean; alreadyCounted: boolean }) {
  return enabled && !webdriver && !alreadyCounted;
}

export type ViewRow = { slug: string; day: string; views: number };

/** Totals by slug over the last `days` days (today included), most viewed first. */
export function totalsSince(rows: ViewRow[], today: string, days = 30): Map<string, number> {
  const cutoff = new Date(`${today}T00:00:00Z`);
  cutoff.setUTCDate(cutoff.getUTCDate() - (days - 1));
  const from = cutoff.toISOString().slice(0, 10);
  const totals = new Map<string, number>();
  for (const row of rows) {
    if (row.day < from || row.day > today) continue;
    totals.set(row.slug, (totals.get(row.slug) ?? 0) + row.views);
  }
  return new Map([...totals].sort((a, b) => b[1] - a[1] || a[0].localeCompare(b[0])));
}

/** Today's date in Vietnam time (UTC+7), used as the key of the counting table. */
export function vnToday(now: Date = new Date()): string {
  return new Date(now.getTime() + 7 * 60 * 60 * 1000).toISOString().slice(0, 10);
}
