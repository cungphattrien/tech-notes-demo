fix: read prices like "35.000" from the old point-of-sale correctly

## Problem
Order 1044 (2 salted coffees) currently totals 70 dong instead of 70.000 dong.
The old point-of-sale writes the price as the string "35.000". JavaScript reads the dot as a decimal point, so "35.000" * 2 = 70.

## Changes
- `parsePrice` turns the price into a number as soon as the data is read, through `normalizeOrder` in `server.ts`.
- Unknown formats ("35,000", "35k", an empty string) raise an error instead of being guessed.
- Added Vitest and 11 tests, including a dedicated test for order 1044.

## How to verify
1. `npm install && npm test`: 11 tests pass.
2. `node src/server.ts`, open http://localhost:3000/orders: order 1044 has `"total": 70000`.

## Not done in this PR
- Orders received from the old machine are not validated yet (negative quantities, missing dish names).
- If `orders.json` contains one price in a wrong format, the server stops right at startup. I would like your opinion: should it stop, or skip that order and write a log?
