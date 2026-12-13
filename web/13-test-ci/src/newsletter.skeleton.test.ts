// The first test suite: one "happy path" example per function. It runs green, but it does not necessarily protect anything (see break-code.ts).
import { describe, expect, it } from "vitest";
import { emailProblem, looksAutomated, normalizeEmail, signupSource } from "./newsletter.ts";

describe("newsletter (skeleton)", () => {
  it("normalizes the email", () => {
    expect(normalizeEmail("  An@Example.com ")).toBe("an@example.com");
  });
  it("a valid email has no problem", () => {
    expect(emailProblem("an@example.com")).toBeNull();
  });
  it("a bad email is reported", () => {
    expect(emailProblem("khong-co-a-cong")).toBe("emailInvalid");
  });
  it("a robot that fills the trap field is recognised", () => {
    expect(looksAutomated({ honeypot: "http://spam", startedAt: "0", now: 10_000 })).toBe(true);
  });
  it("the sign-up source is a path inside the site", () => {
    expect(signupSource("/bai-viet/abc")).toBe("/bai-viet/abc");
  });
});
