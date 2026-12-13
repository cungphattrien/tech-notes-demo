import assert from "node:assert/strict";
import { test } from "node:test";

import { countViews } from "./count-views.ts";
import type { PageOpen } from "./events.ts";
import { generateDayOfTraffic } from "./events.ts";
import { isPostSlug, shouldCountView, totalsSince, vnToday } from "./views.ts";

const PUBLISHED = ["git-co-ban", "zod"];
const pageOpen = (overrides: Partial<PageOpen> = {}): PageOpen => ({
  kind: "page-open", reader: 1, tab: "t1", ip: "203.0.113.1", browser: "Chrome/Windows", slug: "git-co-ban", secondsStayed: 30, webdriver: false, realPage: true, ...overrides,
});
const total = (res: ReturnType<typeof countViews>) => res.table.reduce((t, d) => t + d.views, 0);

test("slug: accepts lowercase letters, digits and hyphens; rejects strange strings", () => {
  for (const ok of ["git-co-ban", "a1"]) assert.equal(isPostSlug(ok), true);
  for (const wrong of ["", "A", "../x", "a--b", 1, "x".repeat(121)]) assert.equal(isPostSlug(wrong), false);
});

test("shouldCountView: a preview, an automated browser and a tab that was already counted are not counted", () => {
  assert.equal(shouldCountView({ enabled: true, webdriver: false, alreadyCounted: false }), true);
  assert.equal(shouldCountView({ enabled: false, webdriver: false, alreadyCounted: false }), false);
  assert.equal(shouldCountView({ enabled: true, webdriver: true, alreadyCounted: false }), false);
  assert.equal(shouldCountView({ enabled: true, webdriver: false, alreadyCounted: true }), false);
});

test("vnToday uses Vietnam time, totalsSince adds up the last 30 days and sorts the most viewed first", () => {
  assert.equal(vnToday(new Date("2026-11-04T18:30:00Z")), "2026-11-05");
  const rows = [
    { slug: "a", day: "2026-11-04", views: 3 },
    { slug: "b", day: "2026-11-04", views: 5 },
    { slug: "a", day: "2026-10-06", views: 4 },
    { slug: "a", day: "2026-10-05", views: 100 },
  ];
  assert.deepEqual([...totalsSince(rows, "2026-11-04")], [["a", 7], ["b", 5]]);
});

test("reloading the page in the same tab counts only once", () => {
  const res = countViews([pageOpen(), pageOpen(), pageOpen()], PUBLISHED, "2026-11-18");
  assert.equal(total(res), 1);
});

test("leaving before 5 seconds, an automated browser and a preview are not counted", () => {
  const res = countViews([pageOpen({ secondsStayed: 4 }), pageOpen({ tab: "t2", webdriver: true }), pageOpen({ tab: "t3", realPage: false })], PUBLISHED, "2026-11-18");
  assert.equal(total(res), 0);
  assert.equal(res.directCalls, 0); // blocked in the browser, the server receives no call at all
});

test("a direct call with a made-up slug or an unpublished post is blocked by the server and leaves no row", () => {
  const res = countViews([{ kind: "direct-call", slug: "no-such-post" }, { kind: "direct-call", slug: "../x" }, { kind: "direct-call", slug: "draft-post" }], PUBLISHED, "2026-11-18");
  assert.equal(res.table.length, 0);
  assert.equal(res.directCalls, 3);
});

test("the table only has slug, day and view count: no IP, no browser, no reader id", () => {
  const res = countViews(generateDayOfTraffic(), ["git-co-ban", "debug-breakpoint", "viet-test-dau-tien", "zod-validation", "rag-la-gi", "seo-nextjs"], "2026-11-18");
  for (const line of res.table) assert.deepEqual(Object.keys(line).sort(), ["day", "slug", "views"]);
});

test("known limit: one person opening the same post in two tabs is counted twice", () => {
  const res = countViews([pageOpen({ tab: "t1" }), pageOpen({ tab: "t2" })], PUBLISHED, "2026-11-18");
  assert.equal(total(res), 2);
});
