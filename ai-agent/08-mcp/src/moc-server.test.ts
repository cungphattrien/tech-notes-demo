import { Client } from "@modelcontextprotocol/sdk/client/index.js";
import { InMemoryTransport } from "@modelcontextprotocol/sdk/inMemory.js";
import { beforeEach, expect, test } from "vitest";

import { resetOrders } from "./orders.ts";
import { createService } from "./moc-server.ts";

// Connect the client to the server in the same process (no child process needed): fast and easy to test.
async function connect(): Promise<Client> {
  const [clientSide, serverSide] = InMemoryTransport.createLinkedPair();
  await createService().connect(serverSide);
  const client = new Client({ name: "test", version: "1.0.0" });
  await client.connect(clientSide);
  return client;
}

const text = (results: Awaited<ReturnType<Client["callTool"]>>) => (results.content as { text: string }[])[0].text;

beforeEach(() => resetOrders());

test("lists all three tools, read-only tools have readOnlyHint", async () => {
  const { tools } = await (await connect()).listTools();
  expect(tools.map((t) => t.name)).toEqual(["get_order", "find_order_by_phone", "add_item"]);
  expect(tools.find((t) => t.name === "get_order")?.annotations?.readOnlyHint).toBe(true);
  expect(tools.find((t) => t.name === "add_item")?.annotations?.readOnlyHint).toBe(false);
});

test("get_order returns the right order", async () => {
  const outcome = await (await connect()).callTool({ name: "get_order", arguments: { order_id: "1042" } });
  expect(JSON.parse(text(outcome))).toMatchObject({ order_id: "1042", status: "đang giao" });
});

test("an order that does not exist: isError, no exception thrown", async () => {
  const outcome = await (await connect()).callTool({ name: "get_order", arguments: { order_id: "9999" } });
  expect(outcome.isError).toBe(true);
  expect(text(outcome)).toBe("Không có đơn 9999.");
});

test("input in the wrong format is blocked by the schema before it reaches the tool code", async () => {
  const outcome = await (await connect()).callTool({ name: "get_order", arguments: { order_id: "104" } });
  expect(outcome.isError).toBe(true);
  expect(text(outcome)).toContain("Mã đơn gồm đúng 4 chữ số");
});

test("add_item only adds to an order that is being brewed", async () => {
  const client = await connect();
  const added = await client.callTool({ name: "add_item", arguments: { order_id: "1041", item: "Bạc xỉu", quantity: 2 } });
  expect(JSON.parse(text(added)).items).toEqual(["cà phê sữa", "bánh mì trứng", "bạc xỉu", "bạc xỉu"]);
  const rejected = await client.callTool({ name: "add_item", arguments: { order_id: "1042", item: "bạc xỉu", quantity: 1 } });
  expect(rejected.isError).toBe(true);
});

test("a quantity outside 1 to 5 is blocked", async () => {
  const outcome = await (await connect()).callTool({ name: "add_item", arguments: { order_id: "1041", item: "bạc xỉu", quantity: 6 } });
  expect(outcome.isError).toBe(true);
});
