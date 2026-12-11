// Know when to report early, and check whether a progress report has all five parts.

/** If the forecast is off by more than this from the original estimate, report at once, do not wait for the deadline. The 25% is my own number. */
export const REPORT_NOW_THRESHOLD = 0.25;

export type Forecast = { expectedHours: number; slipPercent: number; reportNow: boolean };

/** From the hours spent and the hours left (RE-estimated, not the original estimate) work out the total expected hours. */
export function forecast({ originalEstimate, spent, remaining }: { originalEstimate: number; spent: number; remaining: number }): Forecast {
  const expectedHours = spent + remaining;
  const slip = (expectedHours - originalEstimate) / originalEstimate;
  return { expectedHours, slipPercent: Math.round(slip * 100), reportNow: slip >= REPORT_NOW_THRESHOLD };
}

export type Result = { name: string; passed: boolean; advice: string };

// The \b of JavaScript does not treat accented letters as letters, so word boundaries are checked with \p{L}. The reports are in Vietnamese, so the keywords are too.
const word = (pattern: string) => new RegExp(String.raw`(?<!\p{L})(${pattern})(?!\p{L})`, "iu");
const DONE = word("đã xong|đã làm xong|đã hoàn thành");
const IN_PROGRESS = word("đang làm|đang viết|đang sửa");
const BLOCKED = word("vướng|kẹt|rủi ro|chưa chắc|chưa rõ|không vướng|không có gì vướng");
const DATE_MARK = /(thứ (hai|ba|tư|năm|sáu|bảy)|chủ nhật|\d{1,2}\/\d{1,2}|ngày \d{1,2})/iu;
const EXPECTED = word("dự kiến|ước lượng lại|xong vào|xong trước|hoàn thành vào");
const REPORT_BACK = word("báo lại|cập nhật lại|sẽ nhắn lại|báo anh|báo chị");

/** Check the five parts of a progress report with keywords. It only checks presence, not whether the content is right. */
export function checkReport(content: string): Result[] {
  return [
    { name: "What is done", passed: DONE.test(content), advice: "It does not say which part is done." },
    { name: "What is in progress", passed: IN_PROGRESS.test(content), advice: "It does not say which part is in progress." },
    { name: "Where it is blocked (or clearly says nothing is)", passed: BLOCKED.test(content), advice: "It does not mention any blocker or risk; the reader cannot tell whether there is none or you have not thought about it." },
    { name: "Expected finish with a specific date", passed: EXPECTED.test(content) && DATE_MARK.test(content), advice: "The expected finish has no date, or only says 'almost done'. Write a specific date (which weekday, which day)." },
    { name: "When you will report back", passed: REPORT_BACK.test(content), advice: "It does not say when you will report back; the reader has to ask." },
  ];
}
