"use client";

// The editor: type Markdown on the left, preview on the right. Both live in one component and share the two functions above.
import { useState } from "react";

import { parseMarkdown } from "./safe-markdown.ts";
import { Preview } from "./preview.tsx";

export function Editor({ initial = "" }: { initial?: string }) {
  const [source, setSource] = useState(initial);
  return (
    <div style={{ display: "grid", gap: 16, gridTemplateColumns: "1fr 1fr" }}>
      <textarea aria-label="Post content (Markdown)" onChange={(e) => setSource(e.target.value)} rows={16} value={source} />
      <article aria-label="Preview">
        <Preview blocks={parseMarkdown(source)} />
      </article>
    </div>
  );
}
