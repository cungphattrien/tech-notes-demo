// The first approach: no embedded font, a fixed font size. Run: npx tsx first-try.tsx
import { mkdir, writeFile } from "node:fs/promises";

import { ImageResponse } from "next/og";

import { TITLES } from "./src/titles.ts";

await mkdir("out", { recursive: true });
const image = new ImageResponse(
  (
    <div style={{ display: "flex", width: "100%", height: "100%", padding: "64px 72px", background: "#fff9f0", color: "#1b1433", fontSize: 72, fontWeight: 800, lineHeight: 1.12 }}>
      {TITLES.medium}
    </div>
  ),
  { width: 1200, height: 630 },
);
await writeFile("out/1-first-try.png", Buffer.from(await image.arrayBuffer()));
console.log("Wrote out/1-first-try.png");
