// The full test suite: every rule has examples right on both sides of the boundary, including the cases that "must not change behaviour".
import { describe, expect, it } from "vitest";
import { MAX_EMAIL_LENGTH, MIN_FILL_MS, emailProblem, looksAutomated, normalizeEmail, signupSource } from "./newsletter.ts";

describe("normalizeEmail", () => {
  it("trims both ends and lowercases", () => {
    expect(normalizeEmail("  An@Example.com ")).toBe("an@example.com");
  });
  it("keeps the + used as a label", () => {
    expect(normalizeEmail("an+blog@example.com")).toBe("an+blog@example.com");
  });
});

describe("emailProblem", () => {
  it.each([
    ["an@example.com", null],
    ["AN@EXAMPLE.COM  ", null],
    ["", "emailMissing"],
    ["   ", "emailMissing"],
    ["khong-co-a-cong", "emailInvalid"],
    ["an@khong-co-cham", "emailInvalid"],
    ["an @example.com", "emailInvalid"],
    ["a@b@example.com", "emailInvalid"],
  ])("%j → %j", (input, output) => {
    expect(emailProblem(input)).toBe(output);
  });
  it("an email of exactly 254 characters is valid, 255 is not", () => {
    const suffix = "@example.com";
    const exact = "a".repeat(MAX_EMAIL_LENGTH - suffix.length) + suffix;
    expect(exact).toHaveLength(254);
    expect(emailProblem(exact)).toBeNull();
    expect(emailProblem("a" + exact)).toBe("emailInvalid");
  });
});

describe("looksAutomated", () => {
  const now = 1_000_000;
  it("a trap field with text is a robot, even if it was filled in slowly", () => {
    expect(looksAutomated({ honeypot: "http://spam", startedAt: String(now - 60_000), now: now })).toBe(true);
  });
  it("a trap field with only whitespace does not count", () => {
    expect(looksAutomated({ honeypot: "   ", startedAt: String(now - 60_000), now: now })).toBe(false);
  });
  it("filling in faster than 1.5 seconds is a robot, exactly 1.5 seconds is not", () => {
    expect(looksAutomated({ honeypot: "", startedAt: String(now - (MIN_FILL_MS - 1)), now: now })).toBe(true);
    expect(looksAutomated({ honeypot: "", startedAt: String(now - MIN_FILL_MS), now: now })).toBe(false);
  });
  it("with no timestamp we do not penalise the user", () => {
    for (const startedAt of ["", "abc", "0", "-5"]) {
      expect(looksAutomated({ honeypot: "", startedAt, now: now })).toBe(false);
    }
  });
  it("a timestamp in the future (a skewed clock) is not penalised", () => {
    expect(looksAutomated({ honeypot: "", startedAt: String(now + 5_000), now: now })).toBe(false);
  });
});

describe("signupSource", () => {
  it.each([
    ["/bai-viet/abc", "/bai-viet/abc"],
    ["/", "/"],
    ["https://xau.com/", ""],
    ["//xau.com", ""],
    ["bai-viet", ""],
    ["/co khoang trang", ""],
  ])("%j → %j", (input, output) => {
    expect(signupSource(input)).toBe(output);
  });
  it("cuts at 120 characters", () => {
    expect(signupSource("/" + "a".repeat(300))).toHaveLength(120);
  });
});
