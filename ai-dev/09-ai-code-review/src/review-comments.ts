// Each comment from a reviewer (or from AI) is a HYPOTHESIS. Here I turn each comment into a probe that can be run.
// The list of comments below is an illustrative example I wrote by hand, imitating one AI review of the code in monthly-total.ts.
import { totalByMonth, type Entry } from "./monthly-total.ts";

export type ReviewComment = {
  id: number;
  text: string;
  // The function returns true if the described bug is real. undefined: a comment about style, which cannot be checked by running.
  check?: () => boolean;
};

// 6:30 am on 1/12/2026 Vietnam time, which is 23:30 on 30/11 in UTC.
const DEC_1_MORNING: Entry = { at: "2026-12-01T06:30:00+07:00", amount: 29_000, note: "cà phê" };

export const REVIEW_COMMENTS: ReviewComment[] = [
  {
    id: 1,
    text: "getFullYear/getMonth use the time zone of the machine running the code. If the server runs in UTC, an entry at 6:30 am on 1/12 Vietnam time is counted in November.",
    check: () => totalByMonth([{ ...DEC_1_MORNING }], "2026-12") === 0, // this entry belongs to December: 0 means it was counted in the wrong month
  },
  {
    id: 2,
    text: "entries.sort changes the order of the caller's array (sort works in place), so a function that only computes a total has a side effect.",
    check: () => {
      const input: Entry[] = [{ at: "2026-12-02T10:00:00+07:00", amount: 1, note: "b" }, { at: "2026-12-01T10:00:00+07:00", amount: 1, note: "a" }];
      totalByMonth(input, "2026-12");
      return input[0].note === "a";
    },
  },
  {
    id: 3,
    text: 'An invalid month such as "2026-13" will make the function throw.',
    check: () => {
      try {
        totalByMonth([{ ...DEC_1_MORNING }], "2026-13");
        return false; // does not throw: the comment is wrong
      } catch {
        return true;
      }
    },
  },
  {
    id: 4,
    text: "The sort is unnecessary: the total does not depend on the order of the entries, so it can be removed entirely.",
    check: () => {
      const entries: Entry[] = [{ at: "2026-12-02T10:00:00+07:00", amount: 5, note: "b" }, { at: "2026-12-01T10:00:00+07:00", amount: 7, note: "a" }];
      // If reversing the input order does not change the total, then order has no effect, so the sort really is redundant.
      return totalByMonth([...entries], "2026-12") === totalByMonth([...entries].reverse(), "2026-12");
    },
  },
  { id: 5, text: "The variable `key` should have a clearer name, for example `monthOfEntry`." },
];
