// Hide secrets in a piece of text before pasting it to AI. Run: node redact-before-pasting.ts [file]. Without a file it uses the sample log.
import { readFileSync } from "node:fs";

import { redactSecrets } from "./src/secrets.ts";
import { SAMPLE_LOG } from "./src/sample-log.ts";

const text = process.argv[2] ? readFileSync(process.argv[2], "utf8") : SAMPLE_LOG;
const { clean, findings } = redactSecrets(text);
console.log(`--- Text after redaction\n${clean}\n--- Redacted ${findings.length} spots`);
for (const p of findings) console.log(`line ${p.line}: ${p.kind} (starts with ${p.preview})`);
