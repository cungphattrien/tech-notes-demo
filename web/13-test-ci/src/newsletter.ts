// The newsletter sign-up rules shared by the form and the Server Action. All pure functions, so they can be tested.
// The same idea as src/lib/newsletter.ts of the Tech Notes blog (a trimmed version without the CSV export and statistics).
// The database applies the same email rule again inside the subscribe() function.

export const MAX_EMAIL_LENGTH = 254;
const EMAIL = /^[^@\s]+@[^@\s]+\.[^@\s]+$/;

/** A person filling in the form takes a few seconds, a robot a few milliseconds: anything faster than this is ignored. */
export const MIN_FILL_MS = 1500;

export function normalizeEmail(value: string): string {
  return value.trim().toLowerCase();
}

/** Where the email is wrong, as a message code so the form can look up the text in the reader's language. */
export function emailProblem(value: string): "emailMissing" | "emailInvalid" | null {
  const email = normalizeEmail(value);
  if (!email) return "emailMissing";
  if (email.length > MAX_EMAIL_LENGTH || !EMAIL.test(email)) return "emailInvalid";
  return null;
}

/**
 * True if the submission looks like a machine's: the hidden "website" field was filled in, or the form was sent unbelievably fast.
 * Robots still get a normal answer, so they do not know they were filtered.
 */
export function looksAutomated({ honeypot, startedAt, now }: { honeypot: string; startedAt: string; now: number }): boolean {
  if (honeypot.trim()) return true;
  const started = Number(startedAt);
  if (!Number.isFinite(started) || started <= 0) return false; // no timestamp from JavaScript, so we do not penalise the user
  const elapsed = now - started;
  return elapsed >= 0 && elapsed < MIN_FILL_MS;
}

/** Where the sign-up happened (a path on the site), saved so we know which page brings in subscribers. */
export function signupSource(value: string): string {
  return /^\/[\w\-/]*$/.test(value) ? value.slice(0, 120) : "";
}
