// Try the bot with no token or network: build fake updates, feed them into bot.handleUpdate,
// and block every call to Telegram with a transformer to see what the bot meant to send.
import type { Update, UserFromGetMe } from "grammy/types";

import { createBot } from "./src/bot.ts";
import type { Entry } from "./src/expense-book.ts";

// With botInfo the bot does not need to call getMe on Telegram at startup.
const botInfo: UserFromGetMe = {
  id: 1,
  is_bot: true,
  first_name: "Expense book",
  username: "expense_book_bot",
  can_join_groups: false,
  can_read_all_group_messages: false,
  supports_inline_queries: false,
  can_connect_to_business: false,
  has_main_web_app: false,
  has_topics_enabled: false,
  allows_users_to_create_topics: false,
  can_manage_bots: false,
  supports_join_request_queries: false,
};

const recipient = { id: 42, is_bot: false, first_name: "Mình" };
const chat = { id: 42, type: "private" as const, first_name: "Mình" };
const seconds = (isoVN: string) => Math.floor(new Date(`${isoVN}+07:00`).getTime() / 1000);

let updateId = 0;
const message = (text: string, at: string): Update => ({
  update_id: ++updateId,
  message: { message_id: updateId, date: seconds(at), chat, from: recipient, text },
});

const UPDATES: [string, Update][] = [
  ['message "cà phê 35k"', message("cà phê 35k", "2026-12-01T06:30")],
  ['message "/tong"', message("/tong", "2026-12-01T06:31")],
  ["a photo, no text", { update_id: ++updateId, message: { message_id: updateId, date: seconds("2026-12-01T06:32"), chat, from: recipient, photo: [{ file_id: "f", file_unique_id: "u", width: 90, height: 90 }] } }],
  ['EDIT an old message to "cà phê 45k"', { update_id: ++updateId, edited_message: { message_id: 1, date: seconds("2026-12-01T06:30"), edit_date: seconds("2026-12-01T06:33"), chat, from: recipient, text: "cà phê 45k" } }],
  ['message "/tong" again', message("/tong", "2026-12-01T06:34")],
];

async function run(timeUnit: "seconds" | "milliseconds") {
  const book: Entry[] = [];
  const bot = createBot("fake-token", book, { botInfo }, timeUnit);
  const sent: string[] = [];
  // A transformer sits between the bot and Telegram: it records the call and returns a fake result, with no network call.
  bot.api.config.use(async (_prev, method, payload) => {
    sent.push(`${method}: ${(payload as { text?: string }).text ?? ""}`);
    return { ok: true, result: { message_id: 0, date: 0, chat, text: "" } } as never;
  });

  console.log(`--- time counted in ${timeUnit === "seconds" ? "SECONDS (right)" : "MILLISECONDS (wrong)"} ---`);
  for (const [description, update] of UPDATES) {
    sent.length = 0;
    await bot.handleUpdate(update);
    console.log(`${description} → ${sent.length ? sent.join(" | ") : "(the bot did not reply)"}`);
  }
  console.log();
}

await run("seconds");
await run("milliseconds");
