// The version written in a hurry in the first 6 minutes, before asking about the task. Run: node practice/first-attempt.ts
function topNotes(notes: string[]) {
  const counts: Record<string, number> = {};
  for (const n of notes) counts[n] = (counts[n] ?? 0) + 1;
  return Object.entries(counts)
    .map(([note, count]) => ({ note, count }))
    .sort((a, b) => b.count - a.count)
    .slice(0, 3);
}

// The example the interviewer gives.
console.log(topNotes(["cà phê", "Cà phê ", "cơm trưa", "cà phê", "bún bò", "cơm trưa", "  "]));
