# Episode 14 — Looking back at 2 weeks: a checklist for taking over a legacy project

Continues episode 13. After 13 episodes of fixing the order system of the Moc shop (an illustrative character), this episode gathers what was done into a list of questions to ask **before** changing the first line of code in a project you have just inherited, and a draft of handover notes for when you leave a project.

**Important note:** `audit-project.ts` only reads files and only sees what it was written to see (11 questions). Its secret-key patterns cover only a few familiar shapes. It does not run the project's code and does not judge whether the code is good or bad. `handover.ts` does not know the reasons behind decisions or who the contact person is, so it does not invent them.

- `audit-project.ts` (+ 13 tests): 11 questions, each answered pass / missing / warning / not applicable. In a Git repository it only considers the files a person who clones it would get.
- `handover.ts` (+ 6 tests): generates a draft handover from `package.json`, `git log` and the results of `audit-project.ts`.

```bash
node audit-project.ts ../00-starting-point   # the project as first inherited (episode 0): 4/10
node audit-project.ts ../13-readme           # the project after 13 episodes: 10/11
node audit-project.ts <your-project-folder>
node handover.ts ../13-readme --lich-su ..
npm test                                # 19 test
```

Requires Node.js 22.18+ and Git. No `npm install` needed.
