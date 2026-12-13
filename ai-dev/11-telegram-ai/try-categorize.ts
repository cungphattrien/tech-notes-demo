// Run the same note through seven fake "model" kinds, and see the raw answer and the result after validation. Run: node try-categorize.ts
import { fakeModel, type FakeKind } from "./src/model.ts";
import { SYSTEM_PROMPT, Categorizer } from "./src/categorize.ts";

const KINDS: FakeKind[] = ["good", "code-fence", "rambling", "made-up-label", "hijacked", "error", "slow"];
const NOTE = "cà phê";

for (const kind of KINDS) {
  const categorizer = new Categorizer(fakeModel(kind), 300); // a 300 ms deadline to keep it fast; the real app uses 3,000 ms
  let raw = "(no answer)";
  try {
    raw = await fakeModel(kind)({ system: SYSTEM_PROMPT, user: NOTE }, { signal: AbortSignal.timeout(300) });
  } catch {}
  const result = await categorizer.categorize(NOTE);
  console.log(`${kind.padEnd(14)} raw: ${JSON.stringify(raw).slice(0, 62).padEnd(62)} -> ${String(result.category).padEnd(8)} (${result.source})`);
}
