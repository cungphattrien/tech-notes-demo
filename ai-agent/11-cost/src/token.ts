// Estimate the number of tokens of a text. Only a rough estimate (3 characters per token) to compare the ways of working with each other;
// the real token count is done by the model you use, and Vietnamese usually costs more tokens than English.
export const estimateTokens = (text: string): number => Math.ceil(text.length / 3);
