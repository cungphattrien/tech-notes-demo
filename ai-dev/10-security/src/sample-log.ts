// FAKE values for trying the filter. Assembled from several pieces at runtime, so this file does not contain a whole string that looks like a real key
// (GitHub's secret scanning would flag it).
export const FAKE_BOT_TOKEN = `123456789${":"}AAH${"x".repeat(32)}`;
export const FAKE_DB_PASSWORD = `Password${"-"}Fake${"-"}12345`;

// A BOT ERROR log rebuilt for illustration. HTTP libraries often print the request address into the error message,
// and the address of the Telegram Bot API contains the token.
export const SAMPLE_LOG = `[2026-11-13 21:04:11] ERROR sendMessage failed
FetchError: request to https://api.telegram.org/bot${FAKE_BOT_TOKEN}/sendMessage failed, reason: connect ETIMEDOUT
    at ClientRequest.<anonymous> (node_modules/node-fetch/lib/index.js:1491:11)
Running configuration: BOT_TOKEN=${FAKE_BOT_TOKEN} DATABASE_URL=postgres://moc_admin:${FAKE_DB_PASSWORD}@db.example.com:5432/expenses
User: Nguyễn Văn An (0901 000 001, an.nguyen@example.com) sent "ăn trưa 45k"
Running commit: 3f2a9c1 (2026-11-13), order 1041`;
