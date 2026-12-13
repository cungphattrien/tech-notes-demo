// The Telegram bot of the expense-book app, the version with AI categorization. The order in the handler is deliberate:
// record the expense FIRST, ask AI AFTER, and the reply to the user is always sent however AI behaves.
import { Bot, type BotConfig, type Context, webhookCallback } from "grammy";

import { readExpense, vnd } from "./read-expense.ts";
import { CATEGORIES, type Category, type Categorizer } from "./categorize.ts";

export type Entry = { note: string; amount: number; category: Category | null };

const HELP_TEXT = 'Sorry, I did not understand. Send something like "cà phê 35k" to record an expense, or /loai to see the total by category.';

export function totalByCategory(book: Entry[]): string {
  if (book.length === 0) return "No expenses yet.";
  const lines = [...CATEGORIES, null].flatMap((group) => {
    const inGroup = book.filter((k) => k.category === group);
    return inGroup.length ? [`${group ?? "uncategorized"}: ${vnd(inGroup.reduce((t, k) => t + k.amount, 0))}`] : [];
  });
  return lines.join("\n");
}

export function createBot(token: string, categorizer: Categorizer, config?: BotConfig<Context>) {
  const bot = new Bot(token, config);
  const bookByUser = new Map<number, Entry[]>(); // one book per person, like the previous episodes
  const bookOf = (id: number) => bookByUser.get(id) ?? bookByUser.set(id, []).get(id)!;

  bot.on("message:text", async (ctx) => {
    const msg = ctx.message.text.trim();
    const book = bookOf(ctx.from.id);
    if (msg.toLowerCase() === "/loai") return void (await ctx.reply(totalByCategory(book)));
    const doc = readExpense(msg);
    if (!doc) return void (await ctx.reply(HELP_TEXT));

    const entry: Entry = { ...doc, category: null };
    book.push(entry); // 1. record first: if AI breaks, the expense is still there
    const result = await categorizer.categorize(doc.note); // 2. ask AI, with a deadline
    entry.category = result.category; // 3. null if AI failed, timed out or answered in the wrong shape
    await ctx.reply(`Saved: ${doc.note}, ${vnd(doc.amount)} (${result.category ?? "uncategorized"})`);
  });

  bot.catch((err) => console.error(`Error while handling update ${err.ctx.update.update_id}:`, err.error));
  return bot;
}

/** Webhook handler in the Request/Response style. Telegram sends the secret_token (set at setWebhook) in the header X-Telegram-Bot-Api-Secret-Token; if it is wrong or missing, grammY refuses. */
export function createWebhook(bot: Bot, secretToken: string) {
  return webhookCallback(bot, "std/http", { secretToken });
}
