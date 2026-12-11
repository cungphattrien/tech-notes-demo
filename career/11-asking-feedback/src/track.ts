// Read the feedback log (one task per line) and sort the tasks by status on a given date.
// One line looks like: - [x] description | from: who | received: dd/mm/yyyy | due: dd/mm/yyyy | reported: dd/mm/yyyy or "not yet"
export type Task = { done: boolean; description: string; from: string; received: string; due: string; reportedBack: string | null };

const DATE = /^(\d{2})\/(\d{2})\/(\d{4})$/;
const toIso = (date: string): string => {
  const m = DATE.exec(date.trim());
  if (!m) throw new Error(`A date must look like dd/mm/yyyy, but got "${date}"`);
  return `${m[3]}-${m[2]}-${m[1]}`;
};

export function readLog(content: string): Task[] {
  return content.split(/\r?\n/).filter((line) => line.trim() !== "").map((line, i) => {
    const m = /^- \[( |x)\] (.+)$/.exec(line.trim());
    if (!m) throw new Error(`Line ${i + 1} has a wrong shape: "${line}"`);
    const [description, ...parts] = m[2].split("|").map((s) => s.trim());
    const fields = Object.fromEntries(parts.map((p) => [p.split(":")[0].trim(), p.slice(p.indexOf(":") + 1).trim()]));
    for (const key of ["from", "received", "due", "reported"]) if (!(key in fields)) throw new Error(`Line ${i + 1} is missing "${key}"`);
    return { done: m[1] === "x", description, from: fields["from"], received: toIso(fields["received"]), due: toIso(fields["due"]), reportedBack: fields["reported"] === "not yet" ? null : toIso(fields["reported"]) };
  });
}

export type Group = "done and reported back" | "done but not reported back" | "overdue" | "within the deadline";

/** Put one task into a group. `today` is yyyy-mm-dd. A task that is done but not reported back to the person who gave the feedback still counts as "loop not closed". */
export function groupOf(task: Task, today: string): Group {
  if (task.done) return task.reportedBack ? "done and reported back" : "done but not reported back";
  return task.due < today ? "overdue" : "within the deadline";
}

export function summarize(tasks: Task[], today: string): Map<Group, Task[]> {
  const result = new Map<Group, Task[]>([["done but not reported back", []], ["overdue", []], ["within the deadline", []], ["done and reported back", []]]);
  for (const task of tasks) result.get(groupOf(task, today))!.push(task);
  return result;
}
