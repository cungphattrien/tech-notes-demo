// Find and hide things that should not be pasted into an AI chat box: keys, passwords and personal information.
// This is a NET for known shapes, not a shield: a secret with an unusual shape will slip through.
export type Kind = "url-with-password" | "bot-token" | "aws-key" | "jwt" | "password-assignment" | "email" | "phone-number";
export type Finding = { kind: Kind; line: number; preview: string };

// Placeholder values such as "<token>", "your_key", "changeme" (common in .env.example), or spots already hidden, are not real secrets.
const PLACEHOLDER_VALUE = /^(<.*>|your[_-].*|changeme|x{3,}|\*{3,}|env\(.*|\[REDACTED:.*)$/i;

// Order matters: specific rules (bot-token, URL) run before the general rule ("token=...").
const RULES: { kind: Kind; pattern: RegExp }[] = [
  { kind: "url-with-password", pattern: /\b[a-z][a-z0-9+.-]*:\/\/[^\s:@/]+:[^\s@/]+@[^\s/]+/gi },
  { kind: "bot-token", pattern: /(?<!\d)\d{8,10}:[A-Za-z0-9_-]{35}(?![A-Za-z0-9_-])/g },
  { kind: "aws-key", pattern: /\bAKIA[0-9A-Z]{16}\b/g },
  { kind: "jwt", pattern: /\beyJ[\w-]{8,}\.eyJ[\w-]{8,}\.[\w-]{8,}/g },
  { kind: "password-assignment", pattern: /\b\w*(?:api[_-]?key|[_-]key|secret|token|password|mat_khau)\w*\s*[:=]\s*["']?([^\s"',;]{8,})/gi },
  { kind: "email", pattern: /\b[\w.+-]+@[\w-]+(?:\.[\w-]+)+\b/g },
  { kind: "phone-number", pattern: /(?<!\d)(?:\+84|0)(?:[\s.]?\d){9}(?!\d)/g },
];

export function redactSecrets(text: string): { clean: string; findings: Finding[] } {
  const findings: Finding[] = [];
  let clean = text;
  for (const { kind, pattern } of RULES) {
    const before = clean;
    clean = before.replace(pattern, (match: string, ...args: unknown[]) => {
      const offset = args[args.length - 2] as number; // the second-to-last argument of the replace callback is the match offset
      const value = kind === "password-assignment" ? (args[0] as string) : match;
      if (PLACEHOLDER_VALUE.test(value)) return match;
      findings.push({ kind, line: before.slice(0, offset).split("\n").length, preview: `${value.slice(0, 4)}…` });
      return match.replace(value, `[REDACTED:${kind}]`);
    });
  }
  return { clean, findings: findings.sort((a, b) => a.line - b.line) };
}
