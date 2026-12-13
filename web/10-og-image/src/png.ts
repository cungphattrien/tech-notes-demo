// Reads the width and height from the start of a PNG file: an 8-byte signature, then the IHDR chunk (width and height, 4 bytes each, big-endian).
const PNG_SIGNATURE = Buffer.from([0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a]);

export function readPngSize(image: Buffer): { width: number; height: number } {
  if (image.length < 24 || !image.subarray(0, 8).equals(PNG_SIGNATURE)) throw new Error("Not a PNG file");
  return { width: image.readUInt32BE(16), height: image.readUInt32BE(20) };
}
