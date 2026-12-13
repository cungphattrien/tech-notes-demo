// The second way: still marked, but the output HTML is filtered by sanitize-html with an allow list.
import { marked } from "marked";
import sanitizeHtml from "sanitize-html";

import { MALICIOUS_POST } from "./malicious-post.ts";

const html = marked.parse(MALICIOUS_POST, { async: false });
console.log(
  sanitizeHtml(html, {
    allowedTags: ["h2", "h3", "p", "ul", "ol", "li", "strong", "code", "pre", "a", "blockquote"],
    allowedAttributes: { a: ["href"] },
    allowedSchemes: ["http", "https"],
  }),
);
