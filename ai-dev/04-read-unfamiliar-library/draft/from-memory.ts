// FIRST DRAFT: AI wrote it from memory, without reading grammY's source in node_modules.
// Kept for comparison. Run `npx tsc` to see where it is wrong.
import { Bot } from "grammy";

const bot = new Bot("fake-token", {
  botInfo: {
    id: 1,
    is_bot: true,
    first_name: "Expense book",
    username: "expense_book_bot",
    can_join_groups: false,
    can_read_all_group_messages: false,
    supports_inline_queries: false,
  },
});

bot.on("message:text", (ctx) => ctx.reply(`You just sent: ${ctx.message.text}`));

// Follow exactly what grammY prints when there is no error handler.
bot.catch = (err) => console.error("Error:", err.error);
