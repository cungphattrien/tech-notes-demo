// Run: node --test src/config.test.ts
import assert from "node:assert/strict";
import { isAbsolute, join } from "node:path";
import { test } from "node:test";

import { ConfigError, loadConfig, describeConfig } from "./config.ts";

const KEY = "0123456789abcdef0123";

// Call loadConfig and return the errors as "VARIABLE: error", or [] if the configuration is valid.
function errorsOf(env: Record<string, string | undefined>): string[] {
  try {
    loadConfig(env);
    return [];
  } catch (problems) {
    assert.ok(problems instanceof ConfigError);
    return problems.errors.map(({ variable, problems }) => `${variable}: ${problems}`);
  }
}

test("setting the key is enough to run, everything else uses defaults", () => {
  const config = loadConfig({ ORDER_API_KEY: KEY });
  assert.equal(config.PORT, 3000);
  assert.equal(config.NODE_ENV, "development");
  assert.equal(config.LOG_LEVEL, "info");
  assert.equal(config.LOG_REQUESTS, false);
});

test("an empty PORT (like 'PORT=' in a .env file) uses the default instead of becoming 0", () => {
  assert.equal(loadConfig({ PORT: "", ORDER_API_KEY: KEY }).PORT, 3000);
});

test("a numeric PORT is converted to a number", () => {
  assert.equal(loadConfig({ PORT: "8080", ORDER_API_KEY: KEY }).PORT, 8080);
});

test("a wrong PORT is rejected: text, 0, too large, fractional", () => {
  for (const wrong of ["abc", "0", "70000", "30.5", "-1"]) {
    assert.deepEqual(errorsOf({ PORT: wrong, ORDER_API_KEY: KEY }).map((s) => s.split(":")[0]), ["PORT"], `PORT=${wrong}`);
  }
});

test("LOG_REQUESTS=false is a real FALSE, not the string 'false' (which is truthy when coerced)", () => {
  assert.equal(loadConfig({ LOG_REQUESTS: "false", ORDER_API_KEY: KEY }).LOG_REQUESTS, false);
  assert.equal(loadConfig({ LOG_REQUESTS: "true", ORDER_API_KEY: KEY }).LOG_REQUESTS, true);
  assert.equal(loadConfig({ LOG_REQUESTS: "1", ORDER_API_KEY: KEY }).LOG_REQUESTS, true);
  assert.equal(loadConfig({ LOG_REQUESTS: "0", ORDER_API_KEY: KEY }).LOG_REQUESTS, false);
});

test("a mistyped LOG_REQUESTS gives an error, it is not guessed", () => {
  assert.equal(errorsOf({ LOG_REQUESTS: "yes", ORDER_API_KEY: KEY }).length, 1);
});

test("LOG_LEVEL is case-insensitive", () => {
  assert.equal(loadConfig({ LOG_LEVEL: "DEBUG", ORDER_API_KEY: KEY }).LOG_LEVEL, "debug");
});

test("a missing key reports 'not set'; a too-short key reports a length error", () => {
  assert.deepEqual(errorsOf({}), ["ORDER_API_KEY: not set (required)"]);
  assert.deepEqual(errorsOf({ ORDER_API_KEY: "short" }), ["ORDER_API_KEY: must be at least 16 characters long"]);
});

test("several wrong values are all reported in one go", () => {
  const problems = errorsOf({ PORT: "abc", NODE_ENV: "staging", LOG_LEVEL: "verbose" });
  assert.deepEqual(problems.map((s) => s.split(":")[0]), ["PORT", "NODE_ENV", "LOG_LEVEL", "ORDER_API_KEY"]);
});

test("the error message repeats the wrong value, but never prints the secret key", () => {
  const problems = errorsOf({ PORT: "abc", ORDER_API_KEY: "ngan-bi-mat" });
  assert.ok(problems.some((s) => s.includes('"abc"')));
  assert.ok(!problems.join("\n").includes("ngan-bi-mat"));
});

test("a relative ORDERS_FILE is resolved from the project root into an absolute path", () => {
  const config = loadConfig({ ORDER_API_KEY: KEY });
  assert.ok(isAbsolute(config.ORDERS_FILE));
  assert.ok(config.ORDERS_FILE.endsWith(join("data", "orders.json")));
});

test("describeConfig hides the secret key and keeps only its length", () => {
  const description = describeConfig(loadConfig({ ORDER_API_KEY: KEY }));
  assert.equal(description.ORDER_API_KEY, "(set, 20 characters)");
  assert.ok(!JSON.stringify(description).includes(KEY));
});
