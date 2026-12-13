# Moc orders

The server receives and returns the order list of the Moc coffee shop (an illustrative character). The shop's website sends new orders here; staff view the list through `GET /orders`.

## Requirements

- Node.js 22.18 or newer (check with `node --version`). The project runs `.ts` files directly and uses `--env-file` to read `.env`, so an older Node fails.
- npm (comes with Node.js).

## First run

```bash
npm install
npm run setup    # creates .env from .env.example and fills in a random ORDER_API_KEY
npm start        # the server listens on http://localhost:3000
```

Open `http://localhost:3000/orders` in a browser. You will see the list of two sample orders (JSON). If you see it, you are done.

## Run the tests

```bash
npm test
```

Expected result: 23 tests, all `pass`.

## Configuration

All configuration is read from environment variables, and `.env.example` describes each variable with its default value. Only `ORDER_API_KEY` is required; `npm run setup` already filled it in for you. The `.env` file is not committed.

## Folder layout

- `src/server.ts`: the server.
- `src/config.ts`: reads and validates environment variables (everywhere else uses `config`, never `process.env`).
- `data/orders.json`: sample order data.
- `scripts/setup.ts`: creates `.env`.

## Troubleshooting

- `node: .env: not found`: you have not run `npm run setup`.
- `Invalid configuration, the server will not start:` followed by a list: read each line, it says which variable is wrong and why. Fix it in `.env`.
- `Error: listen EADDRINUSE: address already in use`: another program is using port 3000. Change `PORT` in `.env` (for example `PORT=3001`).
