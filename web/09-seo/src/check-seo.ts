// A quick check of the <head> part of a page. It uses regular expressions to stay short: good enough for a head we built ourselves,
// not usable for reading arbitrary HTML from the web (for that, use a real HTML parser).
export type Result = { mark: "✓" | "✗"; message: string };

const pick = (html: string, pattern: RegExp) => html.match(pattern)?.[1];

export function checkSeo(head: string): Result[] {
  const res: Result[] = [];
  const check = (passed: boolean, message: string) => res.push({ mark: passed ? "✓" : "✗", message });

  const title = pick(head, /<title>([^<]*)<\/title>/);
  check(title !== undefined && title.length >= 30 && title.length <= 65, title === undefined ? "Missing <title> tag" : `Title is ${title.length} characters (should be 30–65)`);

  const description = pick(head, /<meta name="description" content="([^"]*)"/);
  check(description !== undefined && description.length >= 120 && description.length <= 160, description === undefined ? "Missing meta description" : `Description is ${description.length} characters (should be 120–160)`);

  const canonical = head.match(/<link rel="canonical" href="([^"]*)"/g) ?? [];
  check(canonical.length === 1 && /href="https?:\/\//.test(canonical[0]), canonical.length === 0 ? "Missing canonical" : canonical.length > 1 ? "More than one canonical" : "Exactly one canonical, and it is a full URL");

  const hreflang = head.match(/<link rel="alternate" hreflang=/g) ?? [];
  check(hreflang.length === 0 || hreflang.length >= 2, hreflang.length === 1 ? "Only one hreflang: at least two are needed (or none)" : `hreflang: ${hreflang.length} links`);

  const ld = [...head.matchAll(/<script type="application\/ld\+json">([\s\S]*?)<\/script>/g)];
  if (ld.length === 0) check(false, "Missing JSON-LD structured data");
  for (const [, message] of ld) {
    try {
      const du = JSON.parse(message);
      check(typeof du["@type"] === "string", `JSON-LD is valid, @type = ${du["@type"]}`);
    } catch {
      check(false, "JSON-LD is unreadable (not valid JSON)");
    }
  }

  check(!/<meta name="robots" content="[^"]*noindex/.test(head), /noindex/.test(head) ? "The page is noindex: Google will not put it in the results" : "Not noindex");
  return res;
}
