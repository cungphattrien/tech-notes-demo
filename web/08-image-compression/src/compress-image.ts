// Compresses one image: rotate by EXIF, shrink to at most 1600 px, convert to WebP. Metadata (camera, GPS) is not kept.
import sharp from "sharp";

import { fitWithin, MAX_IMAGE_WIDTH, pickSmaller } from "./image.ts";

export type Result = { buffer: Buffer; type: string; width: number; height: number; size: number };

export async function compressImage(input: Buffer, max = MAX_IMAGE_WIDTH): Promise<Result> {
  // rotate() without arguments rotates the pixels by the EXIF Orientation tag. It must happen before the EXIF is dropped, otherwise a portrait photo lies sideways.
  const upright = await sharp(input).rotate().toBuffer({ resolveWithObject: true });
  const { width, height } = fitWithin(upright.info.width, upright.info.height, max);
  const resized = width !== upright.info.width;
  const webp = await sharp(upright.data).resize(width, height).webp({ quality: 82 }).toBuffer({ resolveWithObject: true });
  const optimized: Result = { buffer: webp.data, type: "image/webp", width, height, size: webp.data.length };
  const format = (await sharp(input).metadata()).format;
  const original: Result = { buffer: input, type: `image/${format}`, width: upright.info.width, height: upright.info.height, size: input.length };
  return pickSmaller(original, optimized, resized);
}
