// Generates one FAKE day of blog traffic (not real numbers): readers, automated browsers, preview pages and direct calls to the server.
// The IPs use the block 203.0.113.0/24, reserved for examples in documentation.
export type PageOpen = {
  kind: "page-open";
  reader: number; // the sequence number of the real reader (0 for an automated browser)
  tab: string; // one browser tab; sessionStorage only lives inside one tab
  ip: string;
  browser: string;
  slug: string;
  secondsStayed: number;
  webdriver: boolean;
  realPage: boolean; // false = a preview (preview deployment) or running on a local machine
};
export type DirectCall = { kind: "direct-call"; slug: string }; // someone calls the server action directly, without the browser
export type TrafficEvent = PageOpen | DirectCall;

export const PUBLISHED_POSTS = ["git-co-ban", "debug-breakpoint", "viet-test-dau-tien", "zod-validation", "rag-la-gi", "seo-nextjs"];
export const DRAFT_SLUG = "bai-dang-viet-do";

function makeRandom(seed: number): () => number {
  let a = seed;
  return () => {
    a = (a + 0x6d2b79f5) | 0;
    let t = Math.imul(a ^ (a >>> 15), 1 | a);
    t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t;
    return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
  };
}

const BROWSERS = ["Chrome/Windows", "Safari/iPhone", "Chrome/Android", "Firefox/Linux", "Safari/macOS"];

export function generateDayOfTraffic(seed = 11): TrafficEvent[] {
  const r = makeRandom(seed);
  const list: TrafficEvent[] = [];
  const pick = <T>(list: T[]) => list[Math.floor(r() * list.length)];

  // 90 real readers. Each reads 1 to 3 posts; 30% of the opens are "skimming" (leaving within 5 seconds);
  // 25% of the posts are reloaded once or twice in the same tab; 10 people open the same post in two different tabs.
  for (let reader = 1; reader <= 90; reader++) {
    const ip = `203.0.113.${reader}`;
    const browser = pick(BROWSERS);
    const postCount = 1 + Math.floor(r() * 3);
    for (let b = 0; b < postCount; b++) {
      const slug = pick(PUBLISHED_POSTS);
      const tab = `tab-${reader}-${b}`;
      const secondsStayed = r() < 0.3 ? 1 + Math.floor(r() * 4) : 8 + Math.floor(r() * 170);
      const reloads = r() < 0.25 ? 1 + Math.floor(r() * 2) : 0;
      for (let k = 0; k <= reloads; k++) list.push({ kind: "page-open", reader, tab, ip, browser, slug, secondsStayed, webdriver: false, realPage: true });
      if (reader <= 10 && b === 0) list.push({ kind: "page-open", reader, tab: `${tab}-tab-two`, ip, browser, slug, secondsStayed: 60, webdriver: false, realPage: true });
    }
  }
  // 40 views from automated browsers (tests, robots that read pages and run JavaScript).
  for (let i = 0; i < 40; i++) list.push({ kind: "page-open", reader: 0, tab: `bot-${i}`, ip: `203.0.113.${200 + (i % 20)}`, browser: "HeadlessChrome", slug: pick(PUBLISHED_POSTS), secondsStayed: 30, webdriver: true, realPage: true });
  // 20 preview views on a Vercel preview.
  for (let i = 0; i < 20; i++) list.push({ kind: "page-open", reader: 91, tab: `preview-${i}`, ip: "203.0.113.91", browser: "Chrome/Windows", slug: pick(PUBLISHED_POSTS), secondsStayed: 40, webdriver: false, realPage: false });
  // 30 direct calls: made-up slugs, drafts, and strange strings.
  const SPAM = ["bai-khong-ton-tai", DRAFT_SLUG, "../../etc/passwd", "A", "x".repeat(150)];
  for (let i = 0; i < 30; i++) list.push({ kind: "direct-call", slug: i % 3 === 0 ? `made-up-post-${i}` : pick(SPAM) });
  return list;
}
