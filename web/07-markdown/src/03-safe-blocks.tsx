// The third way: Markdown to typed blocks, then to React elements. No step produces an HTML string.
import { renderToStaticMarkup } from "react-dom/server";

import { MALICIOUS_POST } from "./malicious-post.ts";
import { parseMarkdown } from "./safe-markdown.ts";
import { Preview } from "./preview.tsx";

const blocks = parseMarkdown(MALICIOUS_POST);
for (const k of blocks) console.log(JSON.stringify(k));
console.log("\n" + renderToStaticMarkup(<Preview blocks={blocks} />));
