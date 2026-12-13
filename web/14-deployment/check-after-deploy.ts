// A quick check ("smoke test") of an address after a deploy: do the main pages still work, and is the index rule right for this kind of environment?
// Production must let search engines index it and must not point to localhost; preview must be noindex.
// It only sends a few GET requests and changes nothing. Run: node check-after-deploy.ts <base-address> production|preview
export type Kind = "production" | "preview";
export type Fetcher = (url: string) => Promise<{ status: number; headers: { get(name: string): string | null }; text(): Promise<string> }>;
export type CheckResult = { urlPath: string; passed: boolean; details: string };

const PAGES = ["/", "/bai-viet"];

const hasNoindex = (html: string, header: string | null): boolean =>
  /<meta[^>]+name=["']robots["'][^>]*content=["'][^"']*noindex/i.test(html) || /noindex/i.test(header ?? "");

/** The absolute URLs in the canonical and og:* tags that the page points to. */
const urlTrongThe = (html: string): string[] =>
  [...html.matchAll(/<(?:link[^>]+rel=["']canonical["'][^>]*href|meta[^>]+property=["']og:(?:url|image)["'][^>]*content)=["']([^"']+)["']/gi)].map((m) => m[1]!);

export async function checkAfterDeploy(root: string, kind: Kind, fetcher: Fetcher): Promise<CheckResult[]> {
  const result: CheckResult[] = [];
  const g = root.replace(/\/+$/, "");

  for (const urlPath of PAGES) {
    const startedAt = Date.now();
    let r;
    try {
      r = await fetcher(g + urlPath);
    } catch (error) {
      result.push({ urlPath, passed: false, details: `cannot connect (${error instanceof Error ? error.message : "error"})` });
      continue;
    }
    const html = await r.text();
    const ms = Date.now() - startedAt;
    const van: string[] = [];
    if (r.status !== 200) van.push(`status ${r.status}, 200 needed`);
    if (!/<title>[^<]+<\/title>/i.test(html)) van.push("no <title>");
    const noindex = hasNoindex(html, r.headers.get("x-robots-tag"));
    if (kind === "production" && noindex) van.push("production with noindex: search engines will skip this page");
    if (kind === "preview" && !noindex) van.push("preview without noindex: a draft may get indexed");
    if (kind === "production") {
      const localhost = urlTrongThe(html).filter((u) => /localhost|127\.0\.0\.1/.test(u));
      if (localhost.length > 0) van.push(`canonical/og points to localhost (${localhost[0]}); usually caused by a missing NEXT_PUBLIC_SITE_URL at build time`);
    }
    result.push({ urlPath, passed: van.length === 0, details: van.length === 0 ? `200 in ${ms} ms, ${noindex ? "noindex" : "indexable"}` : van.join("; ") });
  }

  try {
    const r = await fetcher(g + "/robots.txt");
    const text = await r.text();
    const chanHet = /^\s*Disallow:\s*\/\s*$/im.test(text);
    const van: string[] = [];
    if (r.status !== 200) van.push(`status ${r.status}, 200 needed`);
    if (kind === "production" && chanHet) van.push("production with a robots.txt that blocks everything (Disallow: /)");
    if (kind === "preview" && !chanHet) van.push("preview with a robots.txt that does not block everything");
    result.push({ urlPath: "/robots.txt", passed: van.length === 0, details: van.length === 0 ? (chanHet ? "blocks everything" : "allows") : van.join("; ") });
  } catch (error) {
    result.push({ urlPath: "/robots.txt", passed: false, details: `cannot connect (${error instanceof Error ? error.message : "error"})` });
  }
  return result;
}

if (process.argv[1]?.endsWith("check-after-deploy.ts")) {
  const [root, kind] = process.argv.slice(2);
  if (!root || (kind !== "production" && kind !== "preview")) throw new Error("Usage: node check-after-deploy.ts <base-address> production|preview");
  const fetcher: Fetcher = (url) => fetch(url, { signal: AbortSignal.timeout(15_000) });
  const res = await checkAfterDeploy(root, kind, fetcher);
  console.log(`${root} (${kind})`);
  for (const k of res) console.log(`  ${k.passed ? "✓" : "✗"} ${k.urlPath}  ${k.details}`);
  const hong = res.filter((k) => !k.passed).length;
  console.log(hong === 0 ? "\nAll passed." : `\n${hong}/${res.length} places failed.`);
  process.exitCode = hong === 0 ? 0 : 1;
}
