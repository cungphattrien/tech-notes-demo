// Test tooling to try the bot with no token or network: build the bot with a fake botInfo, block every call to Telegram
// with a transformer and record it, then feed fake updates into bot.handleUpdate. Shared by the test files.
import type { Update, UserFromGetMe } from "grammy/types";

import { createBot } from "./bot.ts";

const botInfo = {
  id: 1, is_bot: true, first_name: "Expense book", username: "expense_book_bot",
  can_join_groups: false, can_read_all_group_messages: false, supports_inline_queries: false,
  can_connect_to_business: false, has_main_web_app: false, has_topics_enabled: false,
  allows_users_to_create_topics: false, can_manage_bots: false, supports_join_request_queries: false,
} satisfies UserFromGetMe;

const seconds = (isoVN: string) => Math.floor(new Date(`${isoVN}+07:00`).getTime() / 1000);

export function createTestBot() {
  const bot = createBot("fake-token", { botInfo });
  const sent: string[] = [];
  bot.api.config.use(async (_prev, _method, payload) => {
    sent.push((payload as { text?: string }).text ?? "");
    return { ok: true, result: { message_id: 0, date: 0, chat: { id: 0, type: "private", first_name: "" }, text: "" } } as never;
  });

  let updateId = 0;
  const chatOf = (id: number) => ({ id, type: "private" as const, first_name: `Person ${id}` });
  const user = (id: number) => ({ id, is_bot: false, first_name: `Person ${id}` });

  return {
    bot, // for tests that need to call the bot directly when they have a reason
    sent,
    /** User `id` sends `text` at `at` (Vietnam time, ISO format). Returns the bot's reply, or null if the bot stays silent. */
    async send(id: number, text: string, at = "2026-12-01T06:30"): Promise<string | null> {
      sent.length = 0;
      const update: Update = { update_id: ++updateId, message: { message_id: updateId, date: seconds(at), chat: chatOf(id), from: user(id), text } };
      await bot.handleUpdate(update);
      return sent.at(-1) ?? null;
    },
    /** User `id` sends a photo, with no text. */
    async sendPhoto(id: number, at = "2026-12-01T06:30"): Promise<string | null> {
      sent.length = 0;
      const update: Update = { update_id: ++updateId, message: { message_id: updateId, date: seconds(at), chat: chatOf(id), from: user(id), photo: [{ file_id: "f", file_unique_id: "u", width: 90, height: 90 }] } };
      await bot.handleUpdate(update);
      return sent.at(-1) ?? null;
    },
    /** User `id` EDITS the message with id `messageId` to `text` (by default the first message the bot received, with id 1). */
    async edit(id: number, text: string, messageId = 1, at = "2026-12-01T06:30"): Promise<string | null> {
      sent.length = 0;
      const update: Update = { update_id: ++updateId, edited_message: { message_id: messageId, date: seconds(at), edit_date: seconds(at), chat: chatOf(id), from: user(id), text } };
      await bot.handleUpdate(update);
      return sent.at(-1) ?? null;
    },
  };
}
