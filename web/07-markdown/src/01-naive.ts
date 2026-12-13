// The naive way: Markdown to HTML with marked, then put it straight into the page.
import { marked } from "marked";

import { MALICIOUS_POST } from "./malicious-post.ts";

console.log(marked.parse(MALICIOUS_POST, { async: false }));
