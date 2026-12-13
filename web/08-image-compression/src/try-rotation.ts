// A portrait phone photo is usually stored as landscape pixels with the EXIF tag Orientation = 6 ("rotate 90° when displayed").
// If you drop the EXIF without rotating the pixels first, the photo lies sideways. Run: node src/try-rotation.ts
import sharp from "sharp";

import { compressImage } from "./compress-image.ts";

const portraitImage = await sharp({ create: { width: 3000, height: 2000, channels: 3, background: "#c0392b" } })
  .jpeg().withMetadata({ orientation: 6 }).toBuffer();

const meta = await sharp(portraitImage).metadata();
console.log(`Original image: pixels ${meta.width}x${meta.height}, Orientation ${meta.orientation} (an image viewer would show ${meta.height}x${meta.width})`);

const wrong = await sharp(portraitImage).resize({ width: 1600, height: 1600, fit: "inside" }).webp().toBuffer({ resolveWithObject: true });
console.log(`EXIF dropped, not rotated: ${wrong.info.width}x${wrong.info.height}, there is no Orientation left so the image displays sideways`);

const correct = await compressImage(portraitImage);
console.log(`compressImage (rotate first): ${correct.width}x${correct.height}`);
