// Check whether a message that asks for feedback has all five parts. It only checks that each part is PRESENT with keywords and shapes,
// not its quality: a message stuffed with keywords but empty inside still passes (see the last test). The messages are in Vietnamese, so the keywords are too.
export type Check = { name: string; passed: (message: string) => boolean };

const BULLET_COUNT = (message: string) => (message.match(/^\s*(?:[-*]|\d+\.)\s+\S/gmu) ?? []).length;

export const CHECKS: Check[] = [
  { name: "attaches something concrete (a link, a pull request number or a file name)", passed: (message) => /https?:\/\/\S+|PR\s*#?\d+|\b[\w-]+\.(?:ts|tsx|js|md|py|sql)\b/iu.test(message) },
  { name: "says clearly that it wants feedback on one or two things", passed: (message) => /(muốn|xin|nhờ).{0,40}(góp ý|nhận xét|feedback|xem giúp)/iu.test(message) && BULLET_COUNT(message) >= 1 && BULLET_COUNT(message) <= 3 },
  { name: "does not ask a vague question like 'how am I doing'", passed: (message) => !/(làm|học) (thế nào|ra sao)|có ổn không|thấy (em|mình) (sao|thế nào)|cần cải thiện (gì|không)/iu.test(message) },
  { name: "says how long it takes", passed: (message) => /\d+\s*phút/iu.test(message) },
  { name: "has a deadline and an easy way to answer", passed: (message) => /trước\s+(thứ|ngày|\d{1,2}\/\d{1,2})/iu.test(message) && /(comment|bình luận)\s+(thẳng\s+|trực tiếp\s+)?(vào|trong|trên)|trả lời (bằng|ngắn)/iu.test(message) },
];

export function checkRequest(message: string): { check: string; passed: boolean }[] {
  return CHECKS.map(({ name, passed }) => ({ check: name, passed: passed(message) }));
}
