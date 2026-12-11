// Check whether a message that asks a colleague has all six parts. It only checks that each part is PRESENT with keywords and shapes,
// not its quality: a message stuffed with keywords but empty inside still passes (see the last test). The messages are in Vietnamese, so the keywords are too.
export type Check = { name: string; passed: (message: string) => boolean };

export const CHECKS: Check[] = [
  { name: "says what they are doing", passed: (message) => /(em|mình|tôi) đang (làm|chạy|cố|định|thử|viết|sửa)/iu.test(message) },
  { name: "pastes the error verbatim", passed: (message) => /^\s*(\w*Error\b|\w*Exception\b|Traceback|fatal:|npm ERR!)/m.test(message) },
  { name: "says the expectation and the reality", passed: (message) => /(mong đợi|kỳ vọng|đáng lẽ)/iu.test(message) && /(thực tế|thay vì|nhưng)/iu.test(message) },
  { name: "lists at least two things already tried", passed: (message) => /đã thử/iu.test(message) && (message.match(/^\s*(?:[-*]|\d+\.)\s+\S/gmu) ?? []).length >= 2 },
  { name: "gives the environment", passed: (message) => /(windows|macos|linux)/iu.test(message) && /(node|phiên bản|version)\s*v?\d/iu.test(message) },
  { name: "ends with a question", passed: (message) => /\?\s*$/u.test(message.trim()) },
];

export function checkQuestion(message: string): { check: string; passed: boolean }[] {
  return CHECKS.map(({ name, passed }) => ({ check: name, passed: passed(message) }));
}
