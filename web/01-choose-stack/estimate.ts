// Estimate: how many posts fit in the Supabase Free plan (database 500 MB, file storage 1 GB)?
//
//   node estimate.ts                  # use the default numbers
//   node estimate.ts sample-post.md       # measure one real Markdown post of yours
import { readFileSync } from "node:fs";

const MB = 1024 * 1024;
const LIMITS = { databaseMb: 500, storageMb: 1024 }; // supabase.com/pricing, Free plan (11/2026)

// Real measurement from a Tech Notes draft: 1,302 words ≈ 7,972 bytes (Vietnamese with diacritics costs 2–3 bytes per character).
const MEASURED = { words: 1302, bytes: 7972 };

const file = process.argv[2];
const bytesPerWord = file
  ? Buffer.byteLength(readFileSync(file, "utf8")) / readFileSync(file, "utf8").split(/\s+/).filter(Boolean).length
  : MEASURED.bytes / MEASURED.words;

// Assumptions (change them to fit your blog):
const WORDS_PER_POST = 3000; // a long, tutorial-style post
const OVERHEAD = 2; // doubled for the title, description, indexes, old versions… (a conservative estimate)
const IMAGES_PER_POST = 3;
const PHOTO_MB = 4; // an uncompressed phone photo (example)
const COMPRESSED_KB = 300; // the same photo after WebP compression, 1600px wide (example)

const postBytes = bytesPerWord * WORDS_PER_POST * OVERHEAD;
const fmt = (n: number) => Math.floor(n).toLocaleString("vi-VN");

console.log(`One word ≈ ${bytesPerWord.toFixed(1)} bytes → one ${WORDS_PER_POST}-word post ≈ ${fmt(postBytes / 1024)} KB (overhead x${OVERHEAD} included)`);
console.log(`\n1) Text only in the 500 MB database: ~${fmt((LIMITS.databaseMb * MB) / postBytes)} posts`);

const rawImages = IMAGES_PER_POST * PHOTO_MB * MB;
console.log(`2) Stuffing ${IMAGES_PER_POST} original images (${PHOTO_MB} MB each) into the database too: ~${fmt((LIMITS.databaseMb * MB) / (postBytes + rawImages))} posts`);

const compressed = IMAGES_PER_POST * COMPRESSED_KB * 1024;
console.log(`3) Images compressed to ${COMPRESSED_KB} KB kept in the 1 GB Storage, the database only stores the path:`);
console.log(`   database: ~${fmt((LIMITS.databaseMb * MB) / postBytes)} posts · storage: enough images for ~${fmt((LIMITS.storageMb * MB) / compressed)} posts`);
