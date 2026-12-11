// 20-minute exercise: given a list of expense notes, return at most 3 notes that appear most often.
// Rules (after asking about the task): two notes that differ only in upper/lower case or extra spaces are ONE note;
// an empty note is ignored; with the same count, the note that appears first in the array comes first;
// the result shows the normalized form (lower case, no extra spaces).
export type TopRow = { note: string; count: number };

const normalize = (note: string) => note.normalize("NFC").trim().replace(/\s+/g, " ").toLowerCase();

export function topNotes(notes: string[], limit = 3): TopRow[] {
  const counts = new Map<string, number>(); // a Map keeps insertion order, so "appears first" is preserved
  for (const n of notes) {
    const key = normalize(n);
    if (key === "") continue;
    counts.set(key, (counts.get(key) ?? 0) + 1);
  }
  // JavaScript sort is stable (since ES2019): with the same count, the insertion order is kept.
  return [...counts]
    .map(([note, count]) => ({ note, count }))
    .sort((a, b) => b.count - a.count)
    .slice(0, limit);
}
