import assert from "node:assert/strict";
import { test } from "node:test";

import { renderHead } from "./head.ts";
import { checkSeo } from "./check-seo.ts";
import { blogPostingLd, breadcrumbLd, serializeJsonLd } from "./ld.ts";
import { buildSitemapXml, escapeXml } from "./sitemap-xml.ts";

const post = { title: "T", description: "D", url: "https://x.test/a", publishedAt: "2026-11-15", tags: ["a", "b"], authorName: "A", siteName: "S", siteUrl: "https://x.test" };

test("serializeJsonLd does not expose the < character, so it cannot close the script tag", () => {
  const serialized = serializeJsonLd({ name: "</script><script>alert(1)</script>" });
  assert.ok(!serialized.includes("<"));
  assert.deepEqual(JSON.parse(serialized), { name: "</script><script>alert(1)</script>" }); // reading it back still gives the original content
});

test("blogPostingLd: dateModified defaults to datePublished, keywords are joined with commas", () => {
  const ld = blogPostingLd(post);
  assert.equal(ld.dateModified, ld.datePublished);
  assert.equal(ld.keywords, "a, b");
});

test("breadcrumbLd numbers the positions from 1", () => {
  const ld = breadcrumbLd([{ name: "A", url: "u1" }, { name: "B", url: "u2" }]);
  assert.deepEqual(ld.itemListElement.map((m) => m.position), [1, 2]);
});

test("escapeXml handles all five special characters", () => {
  assert.equal(escapeXml(`a&b<c>d"e'f`), "a&amp;b&lt;c&gt;d&quot;e&apos;f");
});

test("sitemap: a URL with & is escaped, the language version and the modified date are present", () => {
  const xml = buildSitemapXml([{ url: "https://x.test/tim?a=1&b=2", lastModified: "2026-11-15", languages: { vi: "https://x.test/v", en: "https://x.test/e" } }]);
  assert.match(xml, /<loc>https:\/\/x\.test\/tim\?a=1&amp;b=2<\/loc>/);
  assert.match(xml, /hreflang="en" href="https:\/\/x\.test\/e"/);
  assert.match(xml, /<lastmod>2026-11-15<\/lastmod>/);
});

test("renderHead escapes the title inside the attribute and skips what is missing", () => {
  const head = renderHead({ title: 'Tiêu đề "có" <dấu>' });
  assert.match(head, /<title>Tiêu đề &quot;có&quot; &lt;dấu&gt;<\/title>/);
  assert.ok(!head.includes("canonical"));
});

test("checkSeo: a lone hreflang and noindex are both reported", () => {
  const head = renderHead({ title: "x".repeat(40), description: "y".repeat(130), canonical: "https://x.test/a", languages: { vi: "https://x.test/a" }, noindex: true, jsonLd: blogPostingLd(post) });
  const error = checkSeo(head).filter((entry) => entry.mark === "✗").map((entry) => entry.message);
  assert.equal(error.length, 2);
  assert.match(error.join(" "), /hreflang/);
  assert.match(error.join(" "), /noindex/);
});

test("checkSeo: broken JSON-LD is reported", () => {
  const head = '<title>t</title><script type="application/ld+json">{not json}</script>';
  assert.ok(checkSeo(head).some((entry) => entry.mark === "✗" && /unreadable/.test(entry.message)));
});
