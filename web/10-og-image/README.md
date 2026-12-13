# Episode 10 — An automatic share image (OG image) for every post

Continues episode 9. Google understands the blog, but when you paste the link into Facebook or Zalo you only see a lonely line of text. This episode builds a 1200x630 share card with `ImageResponse` from Next.js (`next/og`) and measures the places where it usually goes wrong: fonts, long titles, file size.

This is a minimal version that runs without building a whole Next.js app. The function `veTheChiaSe` has the same idea as `src/lib/og/render.tsx` of the Tech Notes blog; in the real blog it is called from the `opengraph-image.tsx` file (details in the post).

- `src/share-card.tsx`: `veTheChiaSe` (ImageResponse + the Be Vietnam Pro font) and `coChuTieuDe` (a long title gets a smaller font).
- `src/png.ts`: reads the size from the start of a PNG file, so we can check without an image library.
- `src/titles.ts`: three sample titles (19, 57 and 199 characters).
- `first-try.tsx`: the first approach (no embedded font, a fixed font size).
- `draw-images.tsx`: draws the three titles, adds one forced font size of 72 for the long title to show the bug, prints the size and the time.
- `src/share-card.test.ts`: 5 test (vitest).
- `assets/fonts/`: Be Vietnam Pro (SemiBold, ExtraBold), SIL OFL licence in `OFL.txt`.

```bash
npm install
npx tsx first-try.tsx
npx tsx draw-images.tsx
npx vitest run
```

The images are written to the `out/` folder (not committed). Needs Node.js 22.18+, next 16.4.4. The timings depend on the machine.
