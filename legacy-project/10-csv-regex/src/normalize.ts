// Each function normalizes ONE cell of the legacy CSV file. Wrong input throws an error with a reason, it is never guessed.
export const MIN_MONEY = 1000; // the Moc shop has no order below 1.000đ; a smaller number almost certainly lost a dot ("35.000" became 35)

// "0901 000 001", "+84 902 000 002", "(090)1000003" → "0901000001". Empty cell: a counter customer with no phone number.
export function normalizePhone(raw: string): string | undefined {
  const clean = raw.replace(/[\s.()-]/g, "").replace(/^\+84/, "0");
  if (clean === "") return undefined;
  if (!/^0\d{9}$/.test(clean)) throw new Error(`phone number "${raw.trim()}" is not valid`);
  return clean;
}

// "03/11/2026", "3-11-26", "2026.11.03" → "2026-11-03". Assumes day before month (the point-of-sale is in Vietnam).
export function normalizeDate(raw: string): string {
  const match = raw.trim().match(/^(?<a>\d{1,4})[/.-](?<b>\d{1,2})[/.-](?<c>\d{1,4})$/);
  if (!match?.groups) throw new Error(`date "${raw.trim()}" has the wrong format`);
  const { a, b, c } = match.groups;
  // If the first number has 4 digits it is the year (yyyy.mm.dd); otherwise it is the day (dd/mm/yyyy or dd-mm-yy).
  const [year, month, date] = a.length === 4 ? [a, b, c] : [c.length === 2 ? `20${c}` : c, b, a];
  const realDate = new Date(Date.UTC(Number(year), Number(month) - 1, Number(date)));
  if (year.length !== 4 || realDate.getUTCFullYear() !== Number(year) || realDate.getUTCMonth() !== Number(month) - 1 || realDate.getUTCDate() !== Number(date)) {
    throw new Error(`date ${raw.trim()} does not exist`);
  }
  return `${year}-${month.padStart(2, "0")}-${date.padStart(2, "0")}`;
}

// "79.000đ", "32,000", "85k", "75000" → a number of dong. "abc" or a number below MIN_MONEY raises an error.
export function normalizeMoney(raw: string): number {
  const match = raw.trim().match(/^(?<digits>\d{1,3}(?:[.,]\d{3})+|\d+)\s*(?<suffix>đ|k)?$/iu);
  if (!match?.groups) throw new Error(`total "${raw.trim()}" cannot be read`);
  const money = Number(match.groups.digits.replace(/[.,]/g, "")) * (match.groups.suffix?.toLowerCase() === "k" ? 1000 : 1);
  if (money < MIN_MONEY) throw new Error(`total ${money}đ is below ${MIN_MONEY}đ, a dot was probably lost`);
  return money;
}

export type Item = { name: string; quantity: number };

// "2 x cà phê sữa; 1x bánh mì trứng" → two items. An item without a quantity counts as 1.
export function splitItems(raw: string): Item[] {
  const items = raw
    .split(";")
    .map((part) => part.trim())
    .filter(Boolean)
    .map((part) => {
      const match = part.match(/^(?:(?<quantity>\d+)\s*[x×]\s*)?(?<name>.+)$/iu)!;
      return { name: match.groups!.name.trim(), quantity: Number(match.groups!.quantity ?? 1) };
    });
  if (items.length === 0) throw new Error("the order has no items");
  return items;
}
