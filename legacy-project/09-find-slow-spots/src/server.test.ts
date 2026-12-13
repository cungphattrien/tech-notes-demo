// Characterization test: capture the CURRENT behavior of server.ts before cleaning up the code.
// It does not ask "is the code correct?", only "after the cleanup, does the server answer exactly as before?".
import type { AddressInfo } from "node:net";
import { afterAll, beforeAll, expect, test } from "vitest";

let baseUrl = "";
let close = () => {};

beforeAll(async () => {
  process.env.PORT = "0"; // port 0: the operating system picks a free port, so it does not clash with a server running on 3000
  const { server } = await import("./server.ts");
  if (!server.listening) await new Promise((resolve) => server.once("listening", resolve));
  baseUrl = `http://localhost:${(server.address() as AddressInfo).port}`;
  close = () => server.close();
});

afterAll(() => close());

test("GET /orders returns the order list exactly as before the cleanup", async () => {
  const response = await fetch(`${baseUrl}/orders`);
  expect(response.status).toBe(200);
  expect(response.headers.get("content-type")).toBe("application/json; charset=utf-8");
  expect(await response.json()).toEqual([
    { id: 1041, customer: "NGUYỄN AN", total: 83000 },
    { id: 1042, customer: "TRẦN BÌNH", total: 32000 },
    { id: 1043, customer: "WALK-IN CUSTOMER", total: 25000 },
    { id: 1044, customer: "LÊ CHI", total: 70000 },
  ]);
});

test("any other path returns 404", async () => {
  const response = await fetch(`${baseUrl}/missing`);
  expect(response.status).toBe(404);
});
