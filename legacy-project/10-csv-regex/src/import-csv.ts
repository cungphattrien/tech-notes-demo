// Import the legacy CSV: every line becomes a valid order, or is rejected WITH a reason and the original text. No line disappears silently.
import { normalizeDate, normalizePhone, normalizeMoney, splitItems, type Item } from "./normalize.ts";
import { splitCsvLine } from "./csv.ts";

export type ImportedOrder = { orderId: string; date: string; customer?: string; phone?: string; items: Item[]; total: number };
export type RejectedRow = { line: number; reason: string; raw: string };
export type ImportResult = { valid: ImportedOrder[]; rejected: RejectedRow[] };

const COLUMNS = ["order_id", "date", "customer", "phone", "items", "total"];

export function importCsv(content: string): ImportResult {
  // Excel often adds a BOM (﻿) at the start of the file, and Windows ends lines with \r\n.
  const [headerLine, ...lines] = content.replace(/^﻿/, "").split(/\r?\n/);
  if (splitCsvLine(headerLine).join(",") !== COLUMNS.join(",")) throw new Error(`The header line must be: ${COLUMNS.join(",")}`);

  const result: ImportResult = { valid: [], rejected: [] };
  lines.forEach((raw, i) => {
    if (raw.trim() === "") return; // blank line at the end of the file
    try {
      const o = splitCsvLine(raw);
      if (o.length !== COLUMNS.length) throw new Error(`${o.length} cells, expected ${COLUMNS.length}`);
      const [orderId, date, customer, phone, items, total] = o;
      result.valid.push({
        orderId: orderId.trim(),
        date: normalizeDate(date),
        customer: customer.trim().replace(/\s+/g, " ") || undefined,
        phone: normalizePhone(phone),
        items: splitItems(items),
        total: normalizeMoney(total),
      });
    } catch (error) {
      result.rejected.push({ line: i + 2, reason: (error as Error).message, raw }); // line 1 is the header, so the first data line is line 2
    }
  });
  return result;
}
