// A 1200x630 share card (Open Graph) for a post, drawn with ImageResponse from Next.js.
// The same idea as src/lib/og/render.tsx of the Tech Notes blog; in the real blog this function is called from the opengraph-image.tsx file.
import { readFile } from "node:fs/promises";
import { join } from "node:path";

import { ImageResponse } from "next/og";

export const OG_SIZE = { width: 1200, height: 630 };

// The font does not depend on the request, so it is read once at module level (the way the Next.js docs recommend).
const boldFont = await readFile(join(process.cwd(), "assets/fonts/BeVietnamPro-ExtraBold.ttf"));
const medium = await readFile(join(process.cwd(), "assets/fonts/BeVietnamPro-SemiBold.ttf"));

/** The longer the title, the smaller the text, so it always fits in three to five lines. */
export function titleFontSize(title: string): number {
  if (title.length <= 40) return 72;
  if (title.length <= 70) return 60;
  return 50;
}

export type ShareCardProps = { title: string; label: string; footer: string };

export function drawShareCard({ title, label, footer }: ShareCardProps, fontSize: number = titleFontSize(title)) {
  return new ImageResponse(
    (
      <div style={{ display: "flex", flexDirection: "column", justifyContent: "space-between", width: "100%", height: "100%", padding: "64px 72px", background: "#fff9f0", color: "#1b1433", fontFamily: "Be Vietnam Pro" }}>
        <div style={{ display: "flex", flexDirection: "column", gap: 28 }}>
          <div style={{ display: "flex", fontSize: 30, fontWeight: 800, color: "#6d4aff" }}>{label}</div>
          <div style={{ display: "flex", fontSize: fontSize, fontWeight: 800, lineHeight: 1.12, letterSpacing: -2 }}>{title}</div>
        </div>
        <div style={{ display: "flex", justifyContent: "space-between", fontSize: 28, fontWeight: 600 }}>
          <div style={{ display: "flex", fontWeight: 800 }}>Tech Notes</div>
          <div style={{ display: "flex", color: "#5b5470" }}>{footer}</div>
        </div>
      </div>
    ),
    {
      ...OG_SIZE,
      fonts: [
        { name: "Be Vietnam Pro", data: medium, weight: 600, style: "normal" },
        { name: "Be Vietnam Pro", data: boldFont, weight: 800, style: "normal" },
      ],
    },
  );
}
