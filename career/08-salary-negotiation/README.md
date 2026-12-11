# Lesson 8 — Negotiate your first salary

Every detail about Minh, company A, Ms. Hanh, the offer letter and the salary numbers is illustrative. It continues lesson 7: company A calls to say an offer will be sent.

- `offer-letter-v2.json` — the offer letter after both sides agreed (illustrative). `offer-letter.json` — the job offer letter of company A (illustrative): 10 million/month, probation at 85% from 01/12/2026 to 31/01/2027.
- `check-offer.ts` — checks the letter against Article 25 (probation at most 60 days) and Article 26 (probation salary at least 85%) of the 2019 Labor Code, with a checklist of items to ask about.
- `compare-offers.ts` — compares 4 options: total gross salary of the first 12 months and the estimated take-home salary after probation (minus 10.5% insurance; only computed when no personal income tax is due).
- `negotiation-email.md` — the email of Minh replying to the offer letter.
- `calculations.test.ts` — 6 tests.

```bash
node check-offer.ts offer-letter.json
node check-offer.ts offer-letter-v2.json
node compare-offers.ts
node --test calculations.test.ts
```

Needs Node.js 22.18+ (runs the .ts file directly, nothing to install). The rules about probation, insurance and tax may change: I am not a lawyer, please check the current documents. The insurance rate of 10.5% and the deduction of 15.5 million/month are numbers I looked up on 12/11/2026 from summary articles, not from the original documents.
