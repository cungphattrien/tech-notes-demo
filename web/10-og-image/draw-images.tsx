// Draws the share card for three titles, and one forced font size of 72 for the long title to show the bug. Run: npx tsx draw-images.tsx
import { mkdir, writeFile } from "node:fs/promises";

import { readPngSize } from "./src/png.ts";
import { TITLES } from "./src/titles.ts";
import { titleFontSize, drawShareCard } from "./src/share-card.tsx";

await mkdir("out", { recursive: true });
const cardProps = (title: string) => ({ title, label: "WEB THỰC CHIẾN · Trung cấp", footer: "9 phút đọc" });

const targets = [
  { file: "2-short", title: TITLES.short, fontSize: titleFontSize(TITLES.short) },
  { file: "3-medium", title: TITLES.medium, fontSize: titleFontSize(TITLES.medium) },
  { file: "4-long-forced-72", title: TITLES.long, fontSize: 72 }, // wrong on purpose: the font size does not change with the length
  { file: "5-long", title: TITLES.long, fontSize: titleFontSize(TITLES.long) },
];

for (const { file, title, fontSize } of targets) {
  const startedAt = performance.now();
  const image = Buffer.from(await drawShareCard(cardProps(title), fontSize).arrayBuffer());
  const ms = Math.round(performance.now() - startedAt);
  await writeFile(`out/${file}.png`, image);
  const { width, height } = readPngSize(image);
  console.log(`out/${file}.png`.padEnd(26), `${String(title.length).padStart(3)} characters, font ${fontSize}px, ${width}x${height}, ${(image.length / 1024).toFixed(1)} KB, ${ms} ms`);
}
