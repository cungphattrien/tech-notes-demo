# Episode 8 — MCP: package the agent's tools

Continues episode 7. The three tools of the Mộc chatbot (`get_order`, `find_order_by_phone`, `add_item`) live inside the chatbot's code. This episode packages them into an MCP server, so the chatbot and an assistant for the counter staff use the same copy.

- `src/orders.ts`, `src/shop-info.ts`: order and menu data (illustrative), as in the earlier episodes.
- `src/moc-server.ts`: the MCP server (official SDK `@modelcontextprotocol/sdk` 1.32.2), talking over stdio. Input schemas are written with Zod.
- `src/mcp-client.ts`: connects to the server by running it as a child process; `callTool` returns the result text and an error flag.
- `src/try-client.ts`: application 1, the counter assistant calls the tools directly.
- `src/try-chatbot.ts`: application 2, the chatbot: converts the MCP tool list into the form the Anthropic API accepts and handles a hand-written tool_use block (no API key needed).
- `src/moc-server.test.ts`: 6 tests, connecting the client to the server in the same process with `InMemoryTransport`.

```bash
npm install
node src/try-client.ts
node src/try-chatbot.ts
npx vitest run
```

Needs Node.js 22.18+ (runs .ts files directly, and the client starts the server with `node src/moc-server.ts`). No ANTHROPIC_API_KEY needed.
