import { expect, test } from "vitest";

import { createLogger, describeError } from "./logger.ts";

test("JSON.stringify cannot write an Error, describeError can", () => {
  const error = new Error("broken");
  expect(JSON.stringify({ error })).toBe('{"error":{}}');
  expect(describeError(error)).toMatchObject({ name: "Error", message: "broken" });
});

test("describeError follows the cause chain down to the root error", () => {
  const error = new Error("Cannot list order 1050", { cause: new TypeError("toUpperCase of undefined") });
  expect(describeError(error).cause).toMatchObject({ name: "TypeError", message: "toUpperCase of undefined" });
});

test("a value that is not an Error (for example throw 'text') can still be logged", () => {
  expect(describeError("text")).toEqual({ name: "NonError", message: "text" });
});

test("a child logger writes the parent fields too, one JSON line per event", () => {
  const lines: string[] = [];
  const log = createLogger((line) => lines.push(line), { app: "orders" }).child({ requestId: "ab12" });
  log.warn("try", { status: 400 });
  expect(lines).toHaveLength(1);
  expect(JSON.parse(lines[0])).toMatchObject({ level: "warn", msg: "try", app: "orders", requestId: "ab12", status: 400 });
});
