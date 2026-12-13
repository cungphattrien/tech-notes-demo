# Episode 6 — RAG: let the agent read the right passage of the policy

`policy.md` is a sample policy of the Mộc shop (illustrative, 14 passages). Instead of sending the whole document with every call,
the program splits it into passages, finds the passages that match the question by keywords, and sends only those.

```bash
npm install
node src/try-search.ts                                  # which passages are chosen for five questions (no model call)
node src/run.ts                                         # find passages + build the prompt + answer, two sample questions
node src/run.ts "Ly cà phê pha sai, em muốn quán đền tiền"   # ask your own question
```

- With `ANTHROPIC_API_KEY`: calls the real Claude (`claude-opus-5-5`, effort `low`).
- Without a key (or with `MOC_OFFLINE=1`): a fake model that just repeats the sentence with the most matching words among the passages sent.
  The passage search is real code in both modes. The real-Claude mode had not been run when the post was written.

What is left: keyword search misses questions that do not use the exact words of the document ("money back" versus "refund").
