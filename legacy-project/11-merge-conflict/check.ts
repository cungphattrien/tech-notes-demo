// Run: node check.ts  (this file is not in Git yet, do not git add it)
import { deliveryFee } from "./src/delivery-fee.ts";

const cases: [string, number, number, number][] = [
  ["empty cart", 0, 2, 0],
  ["120.000đ, 2 km", 120000, 2, 15000],
  ["120.000đ, 5.5 km (rounded up to 6 km, 3 km over the free distance: 3 x 5.000đ)", 120000, 5.5, 30000],
  ["180.000đ, 2 km (the new free-delivery threshold is 200.000đ)", 180000, 2, 15000],
  ["250.000đ, 8 km", 250000, 8, 0],
];
for (const [name, cartTotal, km, expected] of cases) {
  const got = deliveryFee(cartTotal, km);
  console.log(`${got === expected ? "PASS" : "FAIL"} ${name}: got ${got}, expected ${expected}`);
}
