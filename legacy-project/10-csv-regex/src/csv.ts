// Split ONE CSV line into cells. Understands cells in quotes (which may contain commas) and a doubled quote "" as one quote character.
// Limit: a cell cannot contain a line break. For files with multi-line cells use a CSV library.
export function splitCsvLine(line: string): string[] {
  const cells: string[] = [];
  let current = "";
  let inQuotes = false;
  for (let i = 0; i < line.length; i++) {
    const c = line[i];
    if (inQuotes) {
      if (c === '"' && line[i + 1] === '"') {
        current += '"';
        i++;
      } else if (c === '"') inQuotes = false;
      else current += c;
    } else if (c === '"') inQuotes = true;
    else if (c === ",") {
      cells.push(current);
      current = "";
    } else current += c;
  }
  if (inQuotes) throw new Error("the quote is never closed");
  cells.push(current);
  return cells;
}
