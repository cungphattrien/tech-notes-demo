// The map of the probation period: which day is which number, which weekday, and how many real working days there are.
// Run: node timeline.ts
// The start and end dates come from the offer letter adjusted in lesson 8 (illustrative): 01/12/2026 to 29/01/2027 (60 days).
// Holidays: only the public holidays that fall inside this probation period are listed (New Year's Day 01/01).

export const HOLIDAYS = new Set(["2027-01-01"]);
const WEEKDAYS = ["Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"];
const ONE_DAY = 86_400_000;

// Use UTC time for every date calculation, so the result does not change with the time zone of the machine.
const addDays = (date: string, days: number) => new Date(Date.parse(`${date}T00:00:00Z`) + days * ONE_DAY).toISOString().slice(0, 10);
const weekdayOf = (date: string) => new Date(`${date}T00:00:00Z`).getUTCDay();
const format = (date: string) => `${date.slice(8)}/${date.slice(5, 7)}/${date.slice(0, 4)}`;

// Day number N of the probation period (N = 1 is the start date).
export function dayNumber(start: string, n: number): string {
  return addDays(start, n - 1);
}

export function isWorkingDay(date: string): boolean {
  const weekday = weekdayOf(date);
  return weekday !== 0 && weekday !== 6 && !HOLIDAYS.has(date);
}

// The number of working days (not counting Saturday, Sunday, holidays) from the start date to the end date, counting both ends.
export function countWorkingDays(start: string, end: string): number {
  const total = Math.round((Date.parse(end) - Date.parse(start)) / ONE_DAY) + 1;
  return Array.from({ length: total }, (_, i) => addDays(start, i)).filter(isWorkingDay).length;
}

export type Milestone = { day: number; task: string };

export function printMap(start: string, end: string, milestones: Milestone[]): string[] {
  const lines = milestones.map((milestone) => {
    const date = dayNumber(start, milestone.day);
    const note = isWorkingDay(date) ? "" : "  <- not a working day, move it to the next working day";
    return `Day ${String(milestone.day).padStart(2)}: ${format(date)} (${WEEKDAYS[weekdayOf(date)]}) — ${milestone.task}${note}`;
  });
  const totalDays = Math.round((Date.parse(end) - Date.parse(start)) / ONE_DAY) + 1;
  lines.push(`Total: ${totalDays} calendar days, of which ${countWorkingDays(start, end)} working days (without Saturday, Sunday and the holiday 01/01).`);
  return lines;
}

if (import.meta.main) {
  const milestones: Milestone[] = [
    { day: 1, task: "first day: get the machine, accounts, meet the mentor" },
    { day: 3, task: "goal: the project runs in your environment" },
    { day: 8, task: "goal: the first small pull request" },
    { day: 30, task: "meet the mentor for mid-term feedback" },
    { day: 60, task: "end of probation" },
  ];
  for (const line of printMap("2026-12-01", "2027-01-29", milestones)) console.log(line);
}
