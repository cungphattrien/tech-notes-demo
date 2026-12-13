# Episode 8: Git branch, merge and conflict handling, pushing code to a remote

Series: Learn Java from scratch for backend developers. The post: see the Tech Notes blog, series `hoc-java-cho-backend`.

Continues from episode 7 (`../07-git-basics/`). This folder is the project after merging the two branches of the post (the calculation for quán Mộc, sample data):

- branch `buy-2-get-1-promotion`: adds `OrderCalculator.freeCups` (every 3 cups, 1 cup is free) and the test `buy6CupsGet2Free`;
- branch `block-negative-total`: `calculateDiscount` throws `IllegalArgumentException` when the total is negative, with the test `negativeTotalThrows`.

Both branches add a test at the end of `OrderCalculatorTest.java`, so merging causes a conflict; the resolved version keeps both tests (11 test runs).

## Files

- `patches/`: the change of each branch, so the script can rebuild the history.
- `run-demo.sh`: re-runs the Git steps in a temporary folder, using a local bare repo instead of GitHub.

## Run

```bash
mvn test            # Tests run: 11
bash run-demo.sh   # needs Git 2.28+ ; on Windows run it with Git Bash
```
