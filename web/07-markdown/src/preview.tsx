import type { Block } from "./safe-markdown.ts";
import { splitInline } from "./safe-markdown.ts";

// Each block becomes one React element. The author's text is always a "child" of an element, so React escapes special characters itself.
function InlineText({ text }: { text: string }) {
  return (
    <>
      {splitInline(text).map((piece, i) => {
        switch (piece.kind) {
          case "bold":
            return <strong key={i}>{piece.text}</strong>;
          case "code":
            return <code key={i}>{piece.text}</code>;
          case "link":
            return (
              <a href={piece.href} key={i} rel="noopener noreferrer">
                {piece.text}
              </a>
            );
          default:
            return piece.text;
        }
      })}
    </>
  );
}

export function Preview({ blocks }: { blocks: Block[] }) {
  return (
    <>
      {blocks.map((k, i) => {
        switch (k.kind) {
          case "heading":
            return k.level === 2 ? <h2 key={i}><InlineText text={k.text} /></h2> : <h3 key={i}><InlineText text={k.text} /></h3>;
          case "list":
            return <ul key={i}>{k.items.map((m, j) => <li key={j}><InlineText text={m} /></li>)}</ul>;
          case "code":
            return <pre key={i}><code>{k.code}</code></pre>;
          default:
            return <p key={i}><InlineText text={k.text} /></p>;
        }
      })}
    </>
  );
}
