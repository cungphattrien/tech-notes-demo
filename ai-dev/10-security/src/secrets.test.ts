import assert from "node:assert/strict";
import { test } from "node:test";

import { redactSecrets } from "./secrets.ts";
import { FAKE_BOT_TOKEN, SAMPLE_LOG, FAKE_DB_PASSWORD } from "./sample-log.ts";

const kind = (text: string) => redactSecrets(text).findings.map((p) => p.kind);

test("sample log: finds exactly five spots and after redaction no token, password, email or phone number is left", () => {
  const { clean, findings } = redactSecrets(SAMPLE_LOG);
  assert.deepEqual(findings.map((p) => p.kind).sort(), ["bot-token", "bot-token", "email", "phone-number", "url-with-password"]);
  for (const bi of [FAKE_BOT_TOKEN, FAKE_DB_PASSWORD, "an.nguyen@example.com", "0901 000 001"]) assert.equal(clean.includes(bi), false, bi);
});

test("no false positives: commit hashes, dates, order ids, amounts, phone numbers with too few or too many digits", () => {
  const normalText = "Commit 3f2a9c1, ngày 2026-11-13, đơn 1041, ăn trưa 45k, mã 2026111300, số 090100000, số 09010000012";
  assert.deepEqual(redactSecrets(normalText).findings, []);
  assert.equal(redactSecrets(normalText).clean, normalText);
});

test("placeholder values in .env.example are not treated as secrets", () => {
  for (const line of ["BOT_TOKEN=your_token_here", "API_KEY=changeme", "SECRET=<fill this in>", "TOKEN=xxxxxxxxxxxx", 'url = "env(DATABASE_URL)"']) {
    assert.deepEqual(kind(line), [], line);
  }
});

test("password assignment: keep the variable name, hide the value", () => {
  assert.equal(redactSecrets('password = "hunter2hunter2"').clean, 'password = "[REDACTED:password-assignment]"');
  assert.equal(redactSecrets("SUPABASE_SERVICE_ROLE_KEY: abcdef123456").clean, "SUPABASE_SERVICE_ROLE_KEY: [REDACTED:password-assignment]");
});

test("a phone number written in three styles is always hidden", () => {
  for (const phone of ["0901 000 001", "+84 902 000 002", "090.100.0003"]) assert.deepEqual(kind(`gọi ${phone} nhé`), ["phone-number"], phone);
});

test("the sample AWS key from the docs and a JWT are recognized", () => {
  const awsKey = `AKIA${"IOSFODNN7EXAMPLE"}`;
  const jwt = `${"eyJhbGciOiJIUzI1NiJ9"}.${"eyJzdWIiOiIxMjM0In0"}.${"c2lnbmF0dXJlLWdpYQ"}`;
  assert.deepEqual(kind(`key ${awsKey}`), ["aws-key"]);
  assert.deepEqual(kind(`Authorization: Bearer ${jwt}`), ["jwt"]);
});

test("KNOWN LIMIT: a secret of an unusual shape, with no hinting name, slips through the filter", () => {
  assert.deepEqual(kind('const k = "Zq8vN3mT7xL2pR9wB5yC";'), []);
});
