// Simulates the two halves of view counting, in the order of the real blog:
//   1. The browser (view-beacon.tsx): waits 5 seconds, checks shouldCountView, one count per tab per post, then calls the server.
//   2. The server (the SQL function record_post_view): only counts PUBLISHED posts, one row per (post, day), incremented by 1.
import type { TrafficEvent } from "./events.ts";
import { SECONDS_BEFORE_COUNTING, isPostSlug, shouldCountView, type ViewRow } from "./views.ts";

export type RejectReason = "preview, not a real page" | "automated browser" | "left before 5 seconds" | "same tab already counted" | "malformed slug" | "not a published post";
export type CountResult = { table: ViewRow[]; rejected: Map<RejectReason, number>; directCalls: number };

export function countViews(events: TrafficEvent[], publishedPosts: string[], day: string): CountResult {
  const table = new Map<string, number>(); // key "slug|day" -> view count, like the post_views table
  const rejected = new Map<RejectReason, number>();
  const reject = (reason: RejectReason) => rejected.set(reason, (rejected.get(reason) ?? 0) + 1);
  const countedInTab = new Set<string>(); // thay cho sessionStorage: "tab|slug"
  let directCalls = 0;

  // The server half: only accepts a well-formed slug of a published post.
  const recordView = (slug: string) => {
    directCalls++;
    if (!isPostSlug(slug)) return reject("malformed slug");
    if (!publishedPosts.includes(slug)) return reject("not a published post");
    const key = `${slug}|${day}`;
    table.set(key, (table.get(key) ?? 0) + 1);
  };

  for (const event of events) {
    if (event.kind === "direct-call") {
      recordView(event.slug); // does not go through the browser, so only the server can block it
      continue;
    }
    const tabKey = `${event.tab}|${event.slug}`;
    if (!event.realPage) { reject("preview, not a real page"); continue; }
    if (event.webdriver) { reject("automated browser"); continue; }
    if (event.secondsStayed < SECONDS_BEFORE_COUNTING) { reject("left before 5 seconds"); continue; } // the 5-second timer had no time to run
    if (!shouldCountView({ enabled: event.realPage, webdriver: event.webdriver, alreadyCounted: countedInTab.has(tabKey) })) { reject("same tab already counted"); continue; }
    countedInTab.add(tabKey);
    recordView(event.slug);
  }
  const rows = [...table].map(([key, views]) => ({ slug: key.split("|")[0], day: key.split("|")[1], views }));
  return { table: rows, rejected, directCalls };
}
