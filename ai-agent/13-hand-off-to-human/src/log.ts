// The log is in JSON Lines format: one event per line, each with a conversationId to put the whole conversation back together.
// The phone number is masked before writing, because the log outlives the conversation and many people can read it.

export type Event = { kind: string; conversationId: string; [key: string]: unknown };

const PHONE_NUMBER = /(?<!\d)(?:\+84|0)\d{8,9}(?!\d)/gu;
/** "0901000001" → "090*****01": enough to tell two customers apart, not enough to call them back. */
export const maskPhoneNumber = (text: string): string =>
  text.replace(PHONE_NUMBER, (digits) => digits.slice(0, 3) + "*".repeat(digits.length - 5) + digits.slice(-2));

export class Log {
  readonly lines: string[] = [];
  private readonly clock: () => Date;
  constructor(clock: () => Date = () => new Date()) {
    this.clock = clock;
  }
  record(event: Event): void {
    const masked = JSON.parse(maskPhoneNumber(JSON.stringify({ at: this.clock().toISOString(), ...event })));
    this.lines.push(JSON.stringify(masked));
  }
  ofConversation(conversationId: string): Record<string, unknown>[] {
    return this.lines.map((d) => JSON.parse(d)).filter((s) => s.conversationId === conversationId);
  }
}
