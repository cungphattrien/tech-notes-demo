// Fixed information of the Mộc shop (illustrative), same as the data in episode 1.
export const MENU: Record<string, number> = {
  "cà phê đen": 25000,
  "cà phê sữa": 29000,
  "bạc xỉu": 32000,
  "cà phê muối": 35000,
  "bánh mì trứng": 25000,
};

export const OPENING_HOURS = "Mộc mở cửa từ 6:30 đến 22:00 mỗi ngày.";
export const SHIPPING_FEE = "Mộc giao trong bán kính 5 km, phí 15.000đ; đơn từ 150.000đ được miễn phí.";

export function priceList(): string {
  return Object.entries(MENU)
    .map(([item, price]) => `- ${item}: ${price.toLocaleString("vi-VN")}đ`)
    .join("\n");
}
