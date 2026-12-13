// Tooling to try the bot with no token or network: a bot with a fake botInfo, a transformer that blocks every call to Telegram
// and records the message the bot meant to send, then feeds fake updates into bot.handleUpdate.
import type { Update, UserFromGetMe } from "grammy/types";

import { createBot } from "./bot.ts";
import { fakeModel, type FakeKind } from "./model.ts";
import { Categorizer } from "./categorize.ts";

export const botInfo = {
  id: 1, is_bot: true, first_name: "Expense book", username: "expense_book_bot",
  can_join_groups: false, can_read_all_group_messages: false, supports_inline_queries: false,
  can_connect_to_business: false, has_main_web_app: false, has_topics_enabled: false,
  allows_users_to_create_topics: false, can_manage_bots: false, supports_join_request_queries: false,
} satisfies UserFromGetMe;

export function createUpdate(updateId: number, user: number, text: string): Update {
  return {
    update_id: updateId,
    message: { message_id: updateId, date: 1_796_000_000, chat: { id: user, type: "private", first_name: `Person ${user}` }, from: { id: user, is_bot: false, first_name: `Person ${user}` }, text },
  };
}

export function createTestBot(kind: FakeKind, limitMs = 3000) {
  const categorizer = new Categorizer(fakeModel(kind), limitMs);
  const bot = createBot("fake-token", categorizer, { botInfo });
  const sent: string[] = [];
  bot.api.config.use(async (_prev, _method, payload) => {
    sent.push((payload as { text?: string }).text ?? "");
    return { ok: true, result: { message_id: 0, date: 0, chat: { id: 0, type: "private", first_name: "" }, text: "" } } as never;
  });
  let updateId = 0;
  return {
    bot,
    categorizer,
    sent,
    /** User `user` sends `text`; returns the message the bot replied (or null if silent). */
    async send(user: number, text: string): Promise<string | null> {
      sent.length = 0;
      await bot.handleUpdate(createUpdate(++updateId, user, text));
      return sent.at(-1) ?? null;
    },
  };
}
