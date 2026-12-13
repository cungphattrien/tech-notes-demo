// Connect the expense-book app to Telegram through grammY. All the logic stays in handleMessage.
import { Bot, type BotConfig, type Context } from "grammy";

import { handleMessage, type Entry } from "./expense-book.ts";

// timeUnit exists only to show the time-unit bug in the post; real code always uses "seconds".
export function createBot(token: string, book: Entry[], config?: BotConfig<Context>, timeUnit: "seconds" | "milliseconds" = "seconds"): Bot {
  const bot = new Bot(token, config);

  // "message:text" only matches NEW messages with text: it does not match photos, stickers or edited messages.
  bot.on("message:text", async (ctx) => {
    // Telegram sends the time in SECONDS (Unix time), while JavaScript's Date needs milliseconds.
    const at = new Date(timeUnit === "seconds" ? ctx.message.date * 1000 : ctx.message.date);
    await ctx.reply(handleMessage(ctx.message.text, at, book));
  });

  // catch is a FUNCTION that takes an error handler. Without it, an error in a handler makes the bot stop receiving messages.
  bot.catch((err) => console.error(`Error while handling update ${err.ctx.update.update_id}:`, err.error));
  return bot;
}
