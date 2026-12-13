import sharp from "sharp";
import { expect, test } from "vitest";

import { compressImage } from "./compress-image.ts";

const image = (width: number, height: number, orientation?: number) =>
  sharp({ create: { width, height, channels: 3, background: "#3366cc" } }).jpeg().withMetadata(orientation ? { orientation } : {}).toBuffer();

test("a large image is shrunk to 1600 px and converted to WebP", async () => {
  const result = await compressImage(await image(4000, 3000));
  expect(result).toMatchObject({ type: "image/webp", width: 1600, height: 1200 });
});

test("a portrait photo (Orientation 6) is rotated upright before the EXIF is dropped", async () => {
  const result = await compressImage(await image(3000, 2000, 6));
  expect(result.width).toBe(1067);
  expect(result.height).toBe(1600);
  expect((await sharp(result.buffer).metadata()).orientation).toBeUndefined();
});

test("a small image that is not smaller after compression keeps the original", async () => {
  const original = await sharp({ create: { width: 40, height: 40, channels: 3, background: "#fff" } }).webp({ quality: 1, effort: 6 }).toBuffer();
  const result = await compressImage(original);
  expect(result.buffer).toBe(original);
});
