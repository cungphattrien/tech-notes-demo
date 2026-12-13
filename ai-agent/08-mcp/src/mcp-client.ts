// Connect to the Mộc MCP server by running it as a child process. Shared by every application of the shop.
import { Client } from "@modelcontextprotocol/sdk/client/index.js";
import { StdioClientTransport } from "@modelcontextprotocol/sdk/client/stdio.js";

export async function connectToServer(filePath = "src/moc-server.ts"): Promise<Client> {
  const client = new Client({ name: "moc-app", version: "1.0.0" });
  await client.connect(new StdioClientTransport({ command: process.execPath, args: [filePath] }));
  return client;
}

// Call a tool and return the result text, with an error flag.
export async function callTool(client: Client, name: string, rawInput: Record<string, unknown>): Promise<{ content: string; error: boolean }> {
  const results = await client.callTool({ name: name, arguments: rawInput });
  const content = (results.content as { type: string; text?: string }[]).map((part) => part.text ?? "").join("");
  return { content, error: results.isError === true };
}
