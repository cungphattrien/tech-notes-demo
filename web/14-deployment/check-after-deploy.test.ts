import assert from "node:assert/strict";
import { test } from "node:test";
import { checkAfterDeploy, type Fetcher } from "./check-after-deploy.ts";

const page = (opts: { status?: number; robots?: string; header?: string; canonical?: string; title?: string } = {}) =>
  `<html><head>${opts.title ?? "<title>Tech Notes</title>"}${opts.robots ? `<meta name="robots" content="${opts.robots}"/>` : ""}${
    opts.canonical ? `<link rel="canonical" href="${opts.canonical}"/><meta property="og:image" content="${opts.canonical}/og.png"/>` : ""
  }</head><body>x</body></html>`;

const fake = (pages: Record<string, { status?: number; body: string; header?: string }>): Fetcher => async (url) => {
  const urlPath = new URL(url).pathname;
  const t = pages[urlPath] ?? { status: 404, body: "" };
  return { status: t.status ?? 200, headers: { get: (name: string) => (name.toLowerCase() === "x-robots-tag" ? (t.header ?? null) : null) }, text: async () => t.body };
};

const PRODUCTION_PAGES = {
  "/": { body: page({ canonical: "https://example.com" }) },
  "/bai-viet": { body: page({ canonical: "https://example.com/bai-viet" }) },
  "/robots.txt": { body: "User-Agent: *\nAllow: /\nDisallow: /tim-kiem\n" },
};
const PREVIEW_PAGES = {
  "/": { body: page({ robots: "noindex, nofollow" }) },
  "/bai-viet": { body: page({}), header: "noindex" },
  "/robots.txt": { body: "User-Agent: *\nDisallow: /\n" },
};

test("production is right: 200, has a title, can be indexed, robots.txt allows it", async () => {
  const res = await checkAfterDeploy("https://example.com/", "production", fake(PRODUCTION_PAGES));
  assert.equal(res.length, 3);
  assert.ok(res.every((k) => k.passed), JSON.stringify(res));
});

test("preview is right: noindex through a meta tag or the X-Robots-Tag header, robots.txt blocks everything", async () => {
  const res = await checkAfterDeploy("https://preview.example.com", "preview", fake(PREVIEW_PAGES));
  assert.ok(res.every((k) => k.passed), JSON.stringify(res));
});

test("production with noindex or a robots.txt that blocks everything is reported", async () => {
  const res = await checkAfterDeploy("https://example.com", "production", fake(PREVIEW_PAGES));
  assert.equal(res.filter((k) => !k.passed).length, 3);
  assert.match(res[0]!.details, /production with noindex/);
  assert.match(res[2]!.details, /blocks everything/);
});

test("preview without noindex or with a robots.txt that allows is reported", async () => {
  const res = await checkAfterDeploy("https://preview.example.com", "preview", fake(PRODUCTION_PAGES));
  assert.match(res[0]!.details, /preview without noindex/);
  assert.match(res[2]!.details, /does not block everything/);
});

test("production with a canonical or og:image pointing to localhost is reported, mentioning NEXT_PUBLIC_SITE_URL", async () => {
  const res = await checkAfterDeploy("https://example.com", "production", fake({ ...PRODUCTION_PAGES, "/": { body: page({ canonical: "http://localhost:3000" }) } }));
  assert.equal(res[0]!.passed, false);
  assert.match(res[0]!.details, /localhost.*NEXT_PUBLIC_SITE_URL/);
});

test("a status other than 200 and a page without a title are both reported", async () => {
  const res = await checkAfterDeploy("https://example.com", "production", fake({ ...PRODUCTION_PAGES, "/": { status: 500, body: page({ title: "" }) } }));
  assert.match(res[0]!.details, /status 500/);
  assert.match(res[0]!.details, /no <title>/);
});

test("not being able to connect is reported instead of throwing, the other places are still checked", async () => {
  let callCount = 0;
  const fetcher: Fetcher = async (url) => {
    if (++callCount === 1) throw new Error("ECONNREFUSED");
    return fake(PRODUCTION_PAGES)(url);
  };
  const res = await checkAfterDeploy("https://example.com", "production", fetcher);
  assert.match(res[0]!.details, /cannot connect \(ECONNREFUSED\)/);
  assert.equal(res[1]!.passed, true);
});
