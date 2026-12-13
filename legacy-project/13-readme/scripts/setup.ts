// Prepare a new machine with one command: create .env from .env.example and fill in a random ORDER_API_KEY.
// Safe to run many times: if .env already exists it is kept, your key is never overwritten.
import { randomBytes } from "node:crypto";
import { existsSync, readFileSync, writeFileSync } from "node:fs";
import { join } from "node:path";

export function createEnv(dir: string): "da-tao" | "da-co" {
  const target = join(dir, ".env");
  if (existsSync(target)) return "da-co";
  const template = readFileSync(join(dir, ".env.example"), "utf8");
  const key = randomBytes(24).toString("hex");
  writeFileSync(target, template.replace(/^ORDER_API_KEY=.*$/m, () => `ORDER_API_KEY=${key}`));
  return "da-tao";
}

if (process.argv[1]?.endsWith("setup.ts")) {
  const result = createEnv(process.cwd());
  console.log(result === "created" ? "Created .env with a random ORDER_API_KEY." : ".env already exists, kept as it is.");
}
