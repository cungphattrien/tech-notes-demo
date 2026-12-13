// The pure decisions (no real image involved) of the image compression step. The same logic as src/lib/image-optimize.ts of the Tech Notes blog,
// where drawing the image runs in the browser; here we use sharp on Node so it is easy to measure.

// Twice as wide as the post column (720 px) so the image stays sharp on retina screens.
export const MAX_IMAGE_WIDTH = 1600;

// Shrinks so the longest side fits `max`, keeping the ratio. Never enlarges.
export function fitWithin(width: number, height: number, max = MAX_IMAGE_WIDTH): { width: number; height: number } {
  const longest = Math.max(width, height);
  if (longest <= max) return { width, height };
  const scale = max / longest;
  return { width: Math.max(1, Math.round(width * scale)), height: Math.max(1, Math.round(height * scale)) };
}

// A GIF may be animated; recompressing it would freeze it, so leave it alone.
export function shouldOptimize(type: string): boolean {
  return ["image/jpeg", "image/png", "image/webp", "image/avif"].includes(type);
}

// Keep the original if the compressed result is not smaller (the image was already small and compresses well).
// An image whose dimensions were reduced must use the new version, even if it is heavier, so the stored size matches the post.
export function pickSmaller<T extends { size: number }>(original: T, optimized: T | null, resized: boolean): T {
  if (!optimized) return original;
  if (resized) return optimized;
  return optimized.size < original.size ? optimized : original;
}

export function formatBytes(bytes: number): string {
  if (bytes < 1024) return `${bytes} B`;
  if (bytes < 1024 * 1024) return `${Math.round(bytes / 1024)} KB`;
  return `${(bytes / (1024 * 1024)).toLocaleString("vi-VN", { maximumFractionDigits: 1 })} MB`;
}
