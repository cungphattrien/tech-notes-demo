// Renders the editor once with the malicious post, to see what the preview shows. In Next.js, Editor is a Client Component.
import { renderToString } from "react-dom/server";

import { MALICIOUS_POST } from "./malicious-post.ts";
import { Editor } from "./editor.tsx";

console.log(renderToString(<Editor initial={MALICIOUS_POST} />));
