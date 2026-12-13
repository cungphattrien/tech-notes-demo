// A harmless-looking regular expression can freeze a server. Run: node try-redos.ts
const BROKEN = /^(\d+\.?)+$/; // "one or more groups: digits, then maybe a dot"; digits repeated inside a repeated group
const SAFE = /^\d+(\.\d+)*$/; // "digits, then groups: a dot followed by digits"; each character can match in only one way

// Median time of 3 runs (on the first run V8 is still compiling the expression, so it is often unusually slow).
function measureMs(pattern: RegExp, guess: string): number {
  const runs = Array.from({ length: 3 }, () => {
    const startedAt = performance.now();
    pattern.test(guess);
    return performance.now() - startedAt;
  }).sort((a, b) => a - b);
  return runs[1];
}

console.log("Input: n digits 1 followed by an 'x' at the end (no match). Median time, milliseconds:");
for (const n of [22, 24, 26, 28]) {
  const guess = `${"1".repeat(n)}x`;
  console.log(`n=${n}  broken: ${measureMs(BROKEN, guess).toFixed(1).padStart(8)} ms   safe: ${measureMs(SAFE, guess).toFixed(3)} ms`);
}
