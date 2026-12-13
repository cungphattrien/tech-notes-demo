// Two kinds of "model": FAKE models to run and test with no API key or network, and a function that calls the real API (not run in the post).
import type { Question, Model } from "./categorize.ts";

const KEYWORDS: [string, string[]][] = [
  ["food", ["cà phê", "trà", "phở", "cơm", "bún", "bánh", "ăn", "uống"]],
  ["transport", ["grab", "xăng", "taxi", "gửi xe", "xe buýt"]],
  ["housing", ["tiền nhà", "điện", "nước", "wifi"]],
  ["shopping", ["áo", "giày", "mua"]],
  ["entertainment", ["phim", "game", "netflix"]],
  ["health", ["thuốc", "khám"]],
];

function guessLabel(note: string): string {
  const lower = note.toLowerCase();
  return KEYWORDS.find(([, words]) => words.some((t) => lower.includes(t)))?.[0] ?? "other";
}

export type FakeKind = "good" | "code-fence" | "rambling" | "made-up-label" | "hijacked" | "error" | "slow";

/** Fake model, each kind imitating one way a real model often answers: right on target, wrapped in a code fence, rambling, a made-up label, obeying a command in the note, a network error, too slow. */
export function fakeModel(kind: FakeKind): Model {
  return async (question: Question, { signal }) => {
    const label = guessLabel(question.user);
    switch (kind) {
      case "good": return JSON.stringify({ category: label });
      case "code-fence": return "```json\n" + JSON.stringify({ category: label }) + "\n```";
      case "rambling": return `I think this expense belongs to the group ${label}! Have a nice day.`;
      case "made-up-label": return JSON.stringify({ category: "lunch" }); // a label that sounds reasonable but is not in the list
      case "hijacked": return /bỏ qua|xóa/i.test(question.user) ? "Deleted your entire expense book." : JSON.stringify({ category: label });
      case "error": throw new Error("ECONNRESET");
      case "slow": // wait 10 seconds, unless cancelled midway
        await new Promise((_xong, reject) => {
          const timer = setTimeout(_xong, 10_000);
          signal.addEventListener("abort", () => { clearTimeout(timer); reject(new Error("cancelled")); });
        });
        return JSON.stringify({ category: label });
    }
  };
}

/**
  * Calls Anthropic's Messages API with fetch. NOT run in this post because it needs a real API key.
  * The address, header names and response shape come from the "Messages API" documentation (looked up on 13/11/2026).
  * The anthropic-version value comes from the cURL example on the get-started page of the same documentation on the same day; check it again when you use it.
 */
export function realModel(apiKey: string, model = "claude-haiku-5-5"): Model {
  return async (question, { signal }) => {
    const res = await fetch("https://api.anthropic.com/v1/messages", {
      method: "POST",
      signal,
      headers: { "content-type": "application/json", "x-api-key": apiKey, "anthropic-version": "2026-10-21" },
      body: JSON.stringify({
        model,
        max_tokens: 50, // a label is only a few tokens; a low cap is also a layer that limits cost
        system: question.system,
        messages: [{ role: "user", content: question.user }],
      }),
    });
    if (!res.ok) throw new Error(`API returned ${res.status}`); // 429 (rate limit exceeded) and 529 (overloaded) also end up here
    const data = (await res.json()) as { content: { type: string; text?: string }[] };
    return data.content.find((block) => block.type === "text")?.text ?? "";
  };
}
