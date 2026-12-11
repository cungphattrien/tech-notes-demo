// Estimate a task with a range (not one number), calibrate it with your own history, and turn working hours into calendar days.
// Every number in history.json is illustrative (the character Minh), not a measurement from a real team.

export type Task = { task: string; estimatedHours: number; actualHours: number };
export type PlannedTask = { name: string; hours: number };

/** The hours of focused work (writing code, tests, reading code) in one working day. This is my assumption; every person and every team is different. */
export const FOCUSED_HOURS_PER_DAY = 5;

/** Actual divided by estimated: 1.5 means the task took one and a half times the prediction. */
export const slipFactors = (history: Task[]): number[] => history.map((t) => t.actualHours / t.estimatedHours);

/** Nearest-rank percentile: p = 0.8 is the smallest value such that at least 80% of the other values are smaller than or equal to it. */
export function percentile(values: number[], p: number): number {
  if (values.length === 0) throw new Error("At least one value is needed");
  const sorted = [...values].sort((a, b) => a - b);
  const index = Math.min(sorted.length - 1, Math.max(0, Math.ceil(p * sorted.length) - 1));
  return sorted[index]!;
}

/** What percentage of the tasks in the history finished on time or earlier than the original estimate. */
export const onTimeRate = (history: Task[]): number => history.filter((t) => t.actualHours <= t.estimatedHours).length / history.length;

export type EstimateRange = { sumHours: number; usualHours: number; safeHours: number };

/**
 * Add the hours of the small tasks, then multiply by the slip factor from the history:
 * usualHours uses the 50th percentile (half of the time it finishes within this), safeHours uses the 80th percentile.
 */
export function estimate(plannedTasks: PlannedTask[], history: Task[]): EstimateRange {
  const sumHours = plannedTasks.reduce((total, t) => total + t.hours, 0);
  const factors = slipFactors(history);
  return { sumHours, usualHours: sumHours * percentile(factors, 0.5), safeHours: sumHours * percentile(factors, 0.8) };
}

const WEEKDAYS = ["Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"];

/** The weekday name of a day "YYYY-MM-DD". Computed in UTC so it does not depend on the time zone of the machine. */
export const weekdayOf = (date: string): string => WEEKDAYS[new Date(`${date}T00:00:00Z`).getUTCDay()]!;

/**
 * The finishing day if you start at the beginning of the day `start` and work `hoursPerDay` focused hours a day, counting only Monday to Friday.
 * Starting on a weekend counts from the next Monday.
 */
export function finishDate(start: string, hours: number, hoursPerDay = FOCUSED_HOURS_PER_DAY): string {
  const d = new Date(`${start}T00:00:00Z`);
  const isWeekend = () => d.getUTCDay() === 0 || d.getUTCDay() === 6;
  while (isWeekend()) d.setUTCDate(d.getUTCDate() + 1);
  let daysLeft = Math.max(1, Math.ceil(hours / hoursPerDay)) - 1; // the first day is already counted
  while (daysLeft > 0) {
    d.setUTCDate(d.getUTCDate() + 1);
    if (!isWeekend()) daysLeft--;
  }
  return d.toISOString().slice(0, 10);
}
