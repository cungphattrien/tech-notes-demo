// Generate a large list of orders that is always the same on every run (a random number generator with a fixed seed).
import type { Order } from "./orders.ts";

// mulberry32: a small random number generator; the same seed gives the same sequence.
function makeRandom(seed: number): () => number {
  let a = seed;
  return () => {
    a = (a + 0x6d2b79f5) | 0;
    let t = Math.imul(a ^ (a >>> 15), 1 | a);
    t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t;
    return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
  };
}

const DISHES: [string, number][] = [["cà phê đen", 25000], ["cà phê sữa", 29000], ["bạc xỉu", 32000], ["cà phê muối", 35000], ["bánh mì trứng", 25000]];

export function createOrder(orderCount: number, customerCount: number, seed = 42): Order[] {
  const random = makeRandom(seed);
  return Array.from({ length: orderCount }, (_, i) => {
    const hasCustomer = random() < 0.9; // 10% are counter orders, with no customer information
    const n = Math.floor(random() * customerCount);
    const itemCount = 1 + Math.floor(random() * 3);
    return {
      id: 10_000 + i,
      createdAt: new Date(Date.UTC(2026, 0, 1) + i * 600_000).toISOString(),
      source: hasCustomer ? "web" : "legacy-pos",
      ...(hasCustomer ? { customer: { name: `Customer ${n}`, phone: `09${String(10_000_000 + n).padStart(8, "0")}` } } : {}),
      items: Array.from({ length: itemCount }, () => {
        const [name, price] = DISHES[Math.floor(random() * DISHES.length)];
        return { name, price, quantity: 1 + Math.floor(random() * 2) };
      }),
    } satisfies Order;
  });
}
