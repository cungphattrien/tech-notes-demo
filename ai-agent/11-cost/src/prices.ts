// ASSUMED price table (dollars per million tokens) for comparison. It is not the price of any vendor: for real prices see the provider's pricing page.
export type Model = "large" | "small";
export const PRICE_LIST: Record<Model, { input: number; output: number }> = {
  large: { input: 3, output: 15 },
  small: { input: 0.8, output: 4 },
};

// Prompt cache factors, according to Anthropic's documentation (checked on 13/11/2026): a 5-minute cache write = 1.25 times the input price,
// a 1-hour cache write = 2 times, a cache read = 0.1 times (some newer models have an even lower read factor).
export const FACTORS = { write5m: 1.25, write1h: 2, read: 0.1 };

export type CallRecord = {
  model: Model;
  tokensIn: number; // total input tokens of the call
  tokensOut: number;
  cache: "read" | "write5m" | "write1h" | "none"; // how the stable "prefix" part (prefixTokens) is billed
  prefixTokens: number;
};

export function computeCost(turn: CallRecord): number {
  const price = PRICE_LIST[turn.model];
  const variablePart = turn.tokensIn - turn.prefixTokens; // the part that changes with each message, always billed at the normal price
  const prefixFactor = turn.cache === "read" ? FACTORS.read : turn.cache === "write5m" ? FACTORS.write5m : turn.cache === "write1h" ? FACTORS.write1h : 1;
  const input = (variablePart + turn.prefixTokens * prefixFactor) * price.input;
  return (input + turn.tokensOut * price.output) / 1_000_000;
}
