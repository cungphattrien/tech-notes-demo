import { describe, expect, test } from "vitest";

import { readPngSize } from "./png.ts";
import { titleFontSize, drawShareCard } from "./share-card.tsx";
import { TITLES } from "./titles.ts";

const cardProps = (title: string) => ({ title, label: "WEB THỰC CHIẾN · Trung cấp", footer: "9 phút đọc" });
const ve = async (title: string) => {
  const response = drawShareCard(cardProps(title));
  return { response, image: Buffer.from(await response.arrayBuffer()) };
};

describe("titleFontSize", () => {
  test("the longer the title, the smaller the text, the size changes exactly at the 40 and 70 character boundaries", () => {
    expect([40, 41, 70, 71].map((n) => titleFontSize("a".repeat(n)))).toEqual([72, 60, 60, 50]);
  });
});

describe("drawShareCard", () => {
  test("returns a PNG with the right content type", async () => {
    const { response } = await ve(TITLES.medium);
    expect(response.status).toBe(200);
    expect(response.headers.get("content-type")).toBe("image/png");
  });

  test("every title (including the 199-character one) gives a 1200x630 image", async () => {
    for (const title of Object.values(TITLES)) {
      const { image } = await ve(title);
      expect(readPngSize(image)).toEqual({ width: 1200, height: 630 });
    }
  });

  test("the image is lighter than 200 KB (many times under Facebook's 8 MB limit)", async () => {
    for (const title of Object.values(TITLES)) {
      const { image } = await ve(title);
      expect(image.length).toBeLessThan(200 * 1024);
    }
  });
});

describe("readPngSize", () => {
  test("rejects data that is not a PNG", () => {
    expect(() => readPngSize(Buffer.from("this is not an image, just some text"))).toThrow("Not a PNG file");
  });
});
