// Connect the expense-book app to Telegram through grammY. All the logic stays in handleMessage.
import { Bot, type BotConfig, type Context } from "grammy";

import { parseExpense } from "./parse-expense.ts";
import { handleMessage, vnd, type Entry } from "./expense-book.ts";

// timeUnit exists only to show the time-unit bug from the previous post; real code always uses "seconds".
export function createBot(token: string, config?: BotConfig<Context>, timeUnit: "seconds" | "milliseconds" = "seconds"): Bot {
  const bot = new Bot(token, config);
  // Each Telegram user has their own book, keyed by their id. Before, the whole bot shared one array.
  const bookByUser = new Map<number, Entry[]>();

  // "message:text" only matches NEW messages with text: it does not match photos, stickers or edited messages (see the handler below).
  bot.on("message:text", async (ctx) => {
    const user = ctx.from.id;
    let book = bookByUser.get(user);
    if (!book) {
      book = [];
      bookByUser.set(user, book);
    }
    // Telegram sends the time in SECONDS (Unix time), while JavaScript's Date needs milliseconds.
    const at = new Date(timeUnit === "seconds" ? ctx.message.date * 1000 : ctx.message.date);
    const countBefore = book.length;
    const reply = handleMessage(ctx.message.text, at, book);
    // Remember which message created the expense just recorded, so it can be found again when the user edits that message.
    if (book.length > countBefore) book[book.length - 1].messageId = ctx.message.message_id;
    await ctx.reply(reply);
  });

  // The user edits a message already sent (spec v1.3): update exactly the expense that message created, without recording another.
  // The filter is "edited_message:text" (with a colon): an edited message is a separate kind of update, different from "message".
  bot.on("edited_message:text", async (ctx) => {
    const book = bookByUser.get(ctx.from.id) ?? [];
    const entry = book.find((entry) => entry.messageId === ctx.editedMessage.message_id);
    if (!entry) return; // editing a message that is not an expense, or the bot restarted and forgot the book
    const newEntry = parseExpense(ctx.editedMessage.text.trim().normalize("NFC"));
    if (!newEntry) return void (await ctx.reply("I could not read an expense after the edit, so I kept the old one."));
    entry.note = newEntry.note;
    entry.amount = newEntry.amount;
    await ctx.reply(`Edited: ${newEntry.note}, ${vnd(newEntry.amount)}`);
  });

  // catch is a FUNCTION that takes an error handler. Without it, an error in a handler makes the bot stop receiving messages.
  bot.catch((err) => console.error(`Error while handling update ${err.ctx.update.update_id}:`, err.error));
  return bot;
}
