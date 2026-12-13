// Entry point: read the data, build the server, open the port. No other logic is left here.
import { loadOrders } from "./order-file.ts";
import { createOrderServer } from "./order-server.ts";

const ORDERS_FILE = new URL("../data/orders.json", import.meta.url);
const port = Number(process.env.PORT ?? 3000);

export const server = createOrderServer(loadOrders(ORDERS_FILE));
server.listen(port, () => console.log(`Moc orders: http://localhost:${port}/orders`));
