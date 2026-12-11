// Find the time window in which the whole team is working, when each person is in a different time zone.
// Run: node overlap.ts team.json 2026-12-14
import { readFileSync } from "node:fs";
import { pathToFileURL } from "node:url";

export type Person = { name: string; timeZone: string; from: string; to: string };
export type Window = { start: number; end: number }; // UTC milliseconds

// The difference (in minutes) between the wall clock time in that time zone and UTC, at one moment. Daylight saving time is included.
export function offsetMinutes(moment: number, timeZone: string): number {
  const parts = new Intl.DateTimeFormat("en-US", {
    timeZone, hourCycle: "h23", year: "numeric", month: "numeric", day: "numeric", hour: "numeric", minute: "numeric", second: "numeric",
  }).formatToParts(new Date(moment));
  const get = (type: string) => Number(parts.find((p) => p.type === type)?.value);
  const wallClock = Date.UTC(get("year"), get("month") - 1, get("day"), get("hour"), get("minute"), get("second"));
  return Math.round((wallClock - Math.floor(moment / 1000) * 1000) / 60000);
}

// "09:00 on 2026-12-14 in Europe/Berlin" is which UTC moment?
export function localMoment(date: string, time: string, timeZone: string): number {
  const [year, month, dayOfMonth] = date.split("-").map(Number);
  const [h, m] = time.split(":").map(Number);
  const guess = Date.UTC(year, month - 1, dayOfMonth, h, m);
  // Guess that the offset equals the offset at the guessed moment, then refine once (enough even on the day the clocks change).
  const first = guess - offsetMinutes(guess, timeZone) * 60000;
  return guess - offsetMinutes(first, timeZone) * 60000;
}

export function workingWindow(person: Person, date: string): Window {
  return { start: localMoment(date, person.from, person.timeZone), end: localMoment(date, person.to, person.timeZone) };
}

export function intersect(windows: Window[]): Window | null {
  const start = Math.max(...windows.map((w) => w.start));
  const end = Math.min(...windows.map((w) => w.end));
  return end > start ? { start, end } : null;
}

export function clock(moment: number, timeZone: string): string {
  return new Intl.DateTimeFormat("en-GB", { timeZone, hour: "2-digit", minute: "2-digit", hourCycle: "h23" }).format(new Date(moment));
}

function runCommand(args: string[]): void {
  const [file, date] = args;
  if (!file || !date) throw new Error("A file and a date are needed, for example: node overlap.ts team.json 2026-12-14");
  const team = JSON.parse(readFileSync(file, "utf8")) as Person[];
  console.log(`Date ${date}, everyone works from ${team[0].from} to ${team[0].to} in their own time:`);
  for (const person of team) {
    const w = workingWindow(person, date);
    const offset = offsetMinutes(w.start, person.timeZone) / 60;
    console.log(`  ${person.name.padEnd(9)} UTC${offset >= 0 ? "+" : ""}${offset}  = ${clock(w.start, "Asia/Ho_Chi_Minh")}–${clock(w.end, "Asia/Ho_Chi_Minh")} Vietnam time`);
  }
  const shared = intersect(team.map((p) => workingWindow(p, date)));
  if (!shared) return void console.log("There is no hour in which the whole team works.");
  console.log(`Hours in which the whole team works: ${clock(shared.start, "Asia/Ho_Chi_Minh")}–${clock(shared.end, "Asia/Ho_Chi_Minh")} Vietnam time (${(shared.end - shared.start) / 60000} minutes)`);
  for (const person of team) console.log(`  for ${person.name}: ${clock(shared.start, person.timeZone)}–${clock(shared.end, person.timeZone)}`);
}

if (process.argv[1] && import.meta.url === pathToFileURL(process.argv[1]).href) runCommand(process.argv.slice(2));
