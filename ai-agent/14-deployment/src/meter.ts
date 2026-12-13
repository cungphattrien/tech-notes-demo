// In-memory counters and latency measurement, enough to answer "is the agent healthy" without an outside service.
// Lost when the service restarts; a real service should push these numbers to a monitoring system.

export type Summary = {
  messageCount: number;
  answered: number;
  stayedSilent: number;
  handedOff: number;
  handoffsByReason: Record<string, number>;
  rejectedLimit: number;
  rejectedLength: number;
  internalErrors: number;
  latencyMs: { p50: number; p95: number; max: number } | null;
};

/** Nearest-rank percentile on an array that already holds the measurements. */
export function percentile(value: number[], p: number): number {
  const sort = [...value].sort((a, b) => a - b);
  return sort[Math.min(sort.length - 1, Math.max(0, Math.ceil(p * sort.length) - 1))]!;
}

export class Meter {
  messageCount = 0;
  answered = 0;
  stayedSilent = 0;
  handedOff = 0;
  rejectedLimit = 0;
  rejectedLength = 0;
  internalErrors = 0;
  private readonly handoffsByReason: Record<string, number> = {};
  private readonly latency: number[] = [];

  recordHandoff(reason: string): void {
    this.handedOff++;
    this.handoffsByReason[reason] = (this.handoffsByReason[reason] ?? 0) + 1;
  }
  recordLatency(ms: number): void {
    this.latency.push(ms);
  }
  summary(): Summary {
    return {
      messageCount: this.messageCount,
      answered: this.answered,
      stayedSilent: this.stayedSilent,
      handedOff: this.handedOff,
      handoffsByReason: { ...this.handoffsByReason },
      rejectedLimit: this.rejectedLimit,
      rejectedLength: this.rejectedLength,
      internalErrors: this.internalErrors,
      latencyMs: this.latency.length === 0 ? null : { p50: percentile(this.latency, 0.5), p95: percentile(this.latency, 0.95), max: Math.max(...this.latency) },
    };
  }
}
