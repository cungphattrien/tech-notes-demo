// A very small Markdown dialect, turned into typed "blocks" instead of HTML.
// Any text it does not recognise becomes a normal paragraph. Raw HTML is never treated as HTML.
export type Block =
  | { kind: "heading"; level: 2 | 3; text: string }
  | { kind: "paragraph"; text: string }
  | { kind: "list"; items: string[] }
  | { kind: "code"; language: string; code: string };

export function parseMarkdown(source: string): Block[] {
  const lines = source.replace(/\r\n?/g, "\n").split("\n");
  const blocks: Block[] = [];
  let i = 0;
  while (i < lines.length) {
    const d = lines[i].trim();
    const heading = /^(#{2,3})\s+(.+)$/.exec(d);
    const fenceOpen = /^```(\w*)$/.exec(d);
    if (!d) {
      i++;
    } else if (fenceOpen) {
      const code: string[] = [];
      for (i++; i < lines.length && lines[i].trim() !== "```"; i++) code.push(lines[i]);
      i++; // the closing ``` line
      blocks.push({ kind: "code", language: fenceOpen[1] || "text", code: code.join("\n") });
    } else if (heading) {
      blocks.push({ kind: "heading", level: heading[1].length as 2 | 3, text: heading[2].trim() });
      i++;
    } else if (/^[-*]\s+/.test(d)) {
      const items: string[] = [];
      for (; i < lines.length && /^[-*]\s+/.test(lines[i].trim()); i++) items.push(lines[i].trim().replace(/^[-*]\s+/, ""));
      blocks.push({ kind: "list", items });
    } else {
      const text: string[] = [];
      for (; i < lines.length && lines[i].trim() && !/^(#{2,3}\s|```|[-*]\s)/.test(lines[i].trim()); i++) text.push(lines[i].trim());
      blocks.push({ kind: "paragraph", text: text.join(" ") });
    }
  }
  return blocks;
}

export type Piece = { kind: "text" | "bold" | "code"; text: string } | { kind: "link"; text: string; href: string };

// Only http(s) links or paths inside the site are accepted. "javascript:", "data:" and "//host" are treated as plain text.
export function isSafeHref(href: string): boolean {
  return /^https?:\/\//.test(href) || (href.startsWith("/") && !href.startsWith("//"));
}

export function splitInline(text: string): Piece[] {
  const result: Piece[] = [];
  let lastEnd = 0;
  for (const m of text.matchAll(/`([^`]+)`|\*\*([^*]+)\*\*|\[([^\]]+)\]\(([^)\s]+)\)/g)) {
    if (m[3] !== undefined && !isSafeHref(m[4])) continue; // unsafe link: leave it as plain text
    if (m.index > lastEnd) result.push({ kind: "text", text: text.slice(lastEnd, m.index) });
    if (m[1] !== undefined) result.push({ kind: "code", text: m[1] });
    else if (m[2] !== undefined) result.push({ kind: "bold", text: m[2] });
    else result.push({ kind: "link", text: m[3], href: m[4] });
    lastEnd = m.index + m[0].length;
  }
  if (lastEnd < text.length) result.push({ kind: "text", text: text.slice(lastEnd) });
  return result;
}
