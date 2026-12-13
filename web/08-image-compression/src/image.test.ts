import { describe, expect, test } from "vitest";

import { fitWithin, formatBytes, pickSmaller, shouldOptimize } from "./image.ts";

describe("fitWithin", () => {
  test("a large image shrinks by its long side and keeps the ratio", () => {
    expect(fitWithin(6000, 4000)).toEqual({ width: 1600, height: 1067 });
    expect(fitWithin(4000, 6000)).toEqual({ width: 1067, height: 1600 });
  });
  test("an image smaller than the limit stays as it is, no upscaling", () => {
    expect(fitWithin(800, 600)).toEqual({ width: 800, height: 600 });
  });
  test("a very flat image is not rounded down to 0", () => {
    expect(fitWithin(16000, 1)).toEqual({ width: 1600, height: 1 });
  });
});

describe("pickSmaller", () => {
  const original = { size: 100 };
  test("the compressed version is used when it is smaller", () => {
    expect(pickSmaller(original, { size: 60 }, false)).toEqual({ size: 60 });
  });
  test("the compressed version is heavier and the size is unchanged, so keep the original", () => {
    expect(pickSmaller(original, { size: 130 }, false)).toBe(original);
  });
  test("the dimensions were reduced, so use the new version even if it is heavier", () => {
    expect(pickSmaller(original, { size: 130 }, true)).toEqual({ size: 130 });
  });
  test("it cannot be compressed (null), so keep the original", () => {
    expect(pickSmaller(original, null, true)).toBe(original);
  });
});

test("a GIF is not recompressed because it may be animated", () => {
  expect(shouldOptimize("image/gif")).toBe(false);
  expect(shouldOptimize("image/jpeg")).toBe(true);
});

test("formatBytes", () => {
  expect(formatBytes(900)).toBe("900 B");
  expect(formatBytes(340 * 1024)).toBe("340 KB");
});
