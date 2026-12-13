// Simulate the prompt cache as described in Anthropic's documentation: the cache only matches when the PREFIX is identical character by character,
// lives 5 minutes (or 1 hour if chosen) and is refreshed on every use, and does not apply when the prefix is shorter than the minimum.
export type CacheOutcome = "read" | "write" | "none";

export class PromptCache {
  private expiresAt = new Map<string, number>(); // key = model + prefix; value = expiry second
  private ttlSeconds: number;
  private minTokens: number;
  constructor(ttlSeconds: number, minTokens = 512) {
    this.ttlSeconds = ttlSeconds;
    this.minTokens = minTokens;
  }

  use(key: string, prefixTokenCount: number, seconds: number): CacheOutcome {
    if (prefixTokenCount < this.minTokens) return "none"; // too short: no cache, and no error either
    const han = this.expiresAt.get(key);
    this.expiresAt.set(key, seconds + this.ttlSeconds); // both a read and a write refresh the deadline
    return han !== undefined && han >= seconds ? "read" : "write";
  }
}
