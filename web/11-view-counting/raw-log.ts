// The first approach: write EVERY page open into a log table. Run: node raw-log.ts
import { generateDayOfTraffic } from "./src/events.ts";

const visitLog = generateDayOfTraffic().flatMap((event) => (event.kind === "page-open" ? [{ ip: event.ip, browser: event.browser, slug: event.slug }] : []));
console.log(`The log table has ${visitLog.length} rows. First three rows:`);
for (const line of visitLog.slice(0, 3)) console.log(`  ${JSON.stringify(line)}`);

// Just grouping by IP is enough to rebuild one person's reading history.
const byIp = new Map<string, Set<string>>();
for (const { ip, slug } of visitLog) byIp.set(ip, (byIp.get(ip) ?? new Set()).add(slug));
const [firstIp, postsRead] = [...byIp].find(([, post]) => post.size >= 3) ?? [...byIp][0];
console.log(`\nIP ${firstIp} read: ${[...postsRead].join(", ")}`);
console.log(`Rows counted: ${visitLog.length}. Real people in the day: 90 (plus ~40 robots and 20 preview views).`);
