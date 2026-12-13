# Episode 10 — Regex and string handling: import a messy legacy CSV of orders

Continues episode 9. The Moc report is fast now, but the old point-of-sale left a CSV file with thousands of orders typed by many people: dates, phone numbers, money and dishes each written differently. This episode imports that file with regular expressions (regex), and gives one section to the trap that can freeze a server.

- `src/legacy-orders.csv`: a sample file of 9 order lines (with a BOM and `\r\n` line endings like a file exported from Excel). The data is illustrative.
- `src/csv.ts`: `splitCsvLine`, splits one CSV line whose cells may be inside quotes.
- `src/normalize.ts`: normalizes phone numbers, dates, money and the dish list with regex.
- `src/import-csv.ts`: `importCsv`, every line becomes either a valid order or a rejected line with a reason and the original text.
- `import.ts`: prints the import report. `try-naive-ways.ts`: the first two (wrong) approaches. `try-redos.ts`: the regular expression that freezes. `measure-speed.ts`: imports 3.600 lines.
- `src/import-csv.test.ts`: 8 test.

```bash
node import.ts src/legacy-orders.csv
node try-naive-ways.ts
node try-redos.ts
node measure-speed.ts
node --test src/import-csv.test.ts
```

Requires Node.js 22.18+ (runs `.ts` files directly, nothing to install). Timings depend on the machine.
