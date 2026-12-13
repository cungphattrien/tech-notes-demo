// Two different people message the same bot. Reuse the offline approach: fake updates + a transformer.
import type { Update, UserFromGetMe } from "grammy/types";

import { createBot } from "./src/bot.ts";
import type { Entry } from "./src/expense-book.ts";

const botInfo = {
  id: 1, is_bot: true, first_name: "Expense book", username: "expense_book_bot",
  can_join_groups: false, can_read_all_group_messages: false, supports_inline_queries: false,
  can_connect_to_business: false, has_main_web_app: false, has_topics_enabled: false,
  allows_users_to_create_topics: false, can_manage_bots: false, supports_join_request_queries: false,
} satisfies UserFromGetMe;

const book: Entry[] = []; // like src/run-bot.ts: the whole bot has exactly one book
const bot = createBot("fake-token", book, { botInfo });
let reply = "";
bot.api.config.use(async (_prev, _method, payload) => {
  reply = (payload as { text?: string }).text ?? "";
  return { ok: true, result: { message_id: 0, date: 0, chat: { id: 0, type: "private", first_name: "" }, text: "" } } as never;
});

const at = Math.floor(new Date("2026-12-01T06:30+07:00").getTime() / 1000);
let updateId = 0;
function label(id: number, name: string, text: string): Update {
  const user = { id, is_bot: false, first_name: name };
  return { update_id: ++updateId, message: { message_id: updateId, date: at, chat: { id, type: "private", first_name: name }, from: user, text } };
}

for (const [id, name, text] of [[42, "Mình", "cà phê 35k"], [77, "Bạn mình", "trà sữa 32k"], [42, "Mình", "/tong"]] as const) {
  await bot.handleUpdate(label(id, name, text));
  console.log(`${name} (id ${id}) sent "${text}" → ${reply}`);
}
