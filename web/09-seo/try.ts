// Run: node try.ts. Builds the head of a post in two ways and grades it; tries the sitemap; tries the JSON-LD when the title contains malicious code.
import { renderHead } from "./src/head.ts";
import { checkSeo } from "./src/check-seo.ts";
import { blogPostingLd, serializeJsonLd } from "./src/ld.ts";
import { buildSitemapXml } from "./src/sitemap-xml.ts";

const SITE = "https://blog.example.com";
const post = {
  title: "Nén ảnh trước khi upload: từ 8,7 MB xuống 440 KB cho blog",
  description: "Nén ảnh trước khi upload cho blog Next.js: thu nhỏ còn 1600 px, đổi sang WebP, bỏ EXIF và GPS. Có số đo thật, bẫy ảnh dọc bị nằm ngang.",
  url: `${SITE}/bai-viet/nen-anh-truoc-khi-upload`,
  publishedAt: "2026-11-15T08:00:00+07:00",
  tags: ["Next.js", "ảnh", "WebP"],
  authorName: "Tác giả",
  siteName: "Blog mẫu",
  siteUrl: SITE,
};
const ENGLISH_VERSION = `${SITE}/en/posts/compress-images-before-upload`;

const printResult = (name: string, head: string) => {
  console.log(`--- ${name}`);
  for (const entry of checkSeo(head)) console.log(`${entry.mark} ${entry.message}`);
};

// Way 1: only a title, like a page that was just created and nobody has thought about SEO yet.
printResult("A page with only a title", renderHead({ title: "Bài viết" }));

// Way 2: full metadata and JSON-LD, as generateMetadata plus the JSON-LD <script> tag would produce.
printResult("A page with full metadata and JSON-LD", renderHead({
  title: post.title,
  description: post.description,
  canonical: post.url,
  languages: { vi: post.url, en: ENGLISH_VERSION, "x-default": post.url },
  jsonLd: blogPostingLd(post),
}));

console.log("\n--- Sitemap");
console.log(buildSitemapXml([
  { url: post.url, lastModified: post.publishedAt, languages: { vi: post.url, en: ENGLISH_VERSION } },
  { url: `${SITE}/chu-de/web-thuc-chien` },
]));

// The title is set by the writer: if it contains </script>, a naive serialization lets it escape the tag.
console.log("--- JSON-LD when the title contains malicious code");
const doc = blogPostingLd({ ...post, title: 'Bài </script><script>alert("xss")</script>' });
const plainJson = `<script type="application/ld+json">${JSON.stringify(doc)}</script>`;
const safe = `<script type="application/ld+json">${serializeJsonLd(doc)}</script>`;
const countTags = (html: string) => (html.match(/<script/g) ?? []).length;
console.log(`Plain JSON.stringify: ${countTags(plainJson)} <script> tags in the result`);
console.log(`serializeJsonLd:      ${countTags(safe)} <script> tags in the result`);
