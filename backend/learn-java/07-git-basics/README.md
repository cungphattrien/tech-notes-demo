# Episode 7: Git basics, init, add, commit and .gitignore for a Java project

Series: Learn Java from scratch for backend developers. The post: see the Tech Notes blog, series `hoc-java-cho-backend`.

The Maven project of episode 6 (`../06-junit-basics/`, the calculation for quán Mộc, sample data) plus a `.gitignore` file. The Java code does not change.

## Files

- `.gitignore`: ignores `target/`, IDE files and operating system junk files.
- `run-demo.sh`: re-runs the Git commands of the post in a temporary folder (init, add, commit, diff, restore, revert).

## Requirements

Git (tried with 2.56.1), JDK 25 and Maven 3.9 or later (tried with Temurin 25.0.5 and Maven 3.10.1). On Windows run the script with Git Bash.

## Run

```bash
bash run-demo.sh
```

The script sets `user.name` and `user.email` for the temporary repo itself, so it does not change the Git settings on your machine. The commit hash (for example `0fe94c1`) and the date and time will differ from the post, because they depend on when you run it.
