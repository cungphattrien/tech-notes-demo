# Episode 7 — Embeddings: let the agent find policy passages by meaning

Continues episode 6. The keyword search misses questions that do not use the exact words of the document ("compensate" versus "refund").
This episode embeds every passage and the question into vectors with the model `Xenova/multilingual-e5-small`
(runs on your machine, no key needed), then picks the passages whose vectors are closest to the question.

```bash
npm install
npx tsx src/try-meaning.ts    # what a vector is, how similar three sentences are
npx tsx src/compare.ts        # score keyword / by-meaning search on 12 sample questions (argument: number of passages, default 2)
npx tsx src/run.ts            # search by meaning + build the prompt + answer
```

- The first run downloads the model, about 120 MB. You need the network exactly once.
- `@xenova/transformers` 2.17.2 runs on Node 18 or newer. A newer version (`@huggingface/transformers`) needs Node 20+ because of the `sharp` library.
- Without `ANTHROPIC_API_KEY`: the answer step uses a fake model like episode 6. The passage search is real code.
