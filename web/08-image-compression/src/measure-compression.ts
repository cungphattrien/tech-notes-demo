// Measure: the same image compressed in different ways, how much is left? Run: node src/measure-compression.ts <image-file.jpg>
import { readFile } from "node:fs/promises";
import exifReader from "exif-reader";
import sharp from "sharp";

import { fitWithin, formatBytes } from "./image.ts";

const file = process.argv[2];
if (!file) throw new Error("Usage: node src/measure-compression.ts <image-file.jpg>");
const original = await readFile(file);
const meta = await sharp(original).metadata();
const exif = meta.exif ? exifReader(meta.exif) : undefined;
console.log(`Original image: ${meta.width}x${meta.height}, ${formatBytes(original.length)}, camera: ${exif?.Image?.Make} ${exif?.Image?.Model}, GPS: ${exif?.GPSInfo ? "yes" : "no"}`);

const { width, height } = fitWithin(meta.width!, meta.height!);
const ways: [string, () => Promise<Buffer>][] = [
  ["JPEG q82, keep the original size", () => sharp(original).jpeg({ quality: 82 }).toBuffer()],
  [`JPEG q82, shrunk to ${width}x${height}`, () => sharp(original).resize(width, height).jpeg({ quality: 82 }).toBuffer()],
  [`WebP q82, shrunk to ${width}x${height}`, () => sharp(original).resize(width, height).webp({ quality: 82 }).toBuffer()],
  [`AVIF q50, shrunk to ${width}x${height}`, () => sharp(original).resize(width, height).avif({ quality: 50 }).toBuffer()],
];
for (const [name, run] of ways) {
  const startedAt = performance.now();
  const output = await run();
  const info = await sharp(output).metadata();
  console.log(`${name}: ${formatBytes(output.length)} (${Math.round(performance.now() - startedAt)} ms, EXIF kept: ${info.exif ? "yes" : "no"})`);
}
