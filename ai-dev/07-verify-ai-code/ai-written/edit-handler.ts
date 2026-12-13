// Code "AI wrote" when asked: "when the user edits a message, update the expense already recorded".
// This is a version I built to illustrate, not taken from one particular AI run. It reads very plausibly and has three made-up things.
import { Bot } from "grammy";

import { parseExpense } from "../src/parse-expense.ts";
import type { Entry } from "../src/expense-book.ts";

const bot = new Bot("fake-token");
const bookByUser = new Map<number, Entry[]>();

bot.on("edited_message.text", async (ctx) => {
  const book = bookByUser.get(ctx.from.id) ?? [];
  const newEntry = parseExpense(ctx.editedMessage.text ?? "");
  book.update(ctx.editedMessage.message_id, newEntry);
  await ctx.replyWithMarkdown("Expense updated");
});

console.log("The edit-message handler is registered.");
