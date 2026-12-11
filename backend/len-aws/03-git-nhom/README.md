# Part 3 (stage 4): Git flow, rebase and pull request for team projects

Series: Deploy Spring Boot to AWS with CI/CD (`deploy-spring-boot-aws`). This part is independent and does not need `order-api`.
`scenario.sh` simulates a team of two (An and Binh) on the origin repo `origin.git` (only a folder, no GitHub needed):
two feature branches change the same function `calculateTotal`, merge and rebase to update a branch from `main`, squash, and
`--force-with-lease` protects the commits of other people. The Merge button of GitHub is simulated by a third copy. The data of the Moc shop is illustrative.

## Run

```bash
docker build -t moc-git .      # Ubuntu 26.04 + JDK 25 + Git, a normal user called moc
docker run --rm moc-git        # runs the whole script and prints the output
docker run --rm -it moc-git bash   # or open a shell, open scenario.sh and type the commands one by one
```

`sample-output.txt` is the output of one run; the commit hashes (the first 7 characters of every `git log` line) differ on every run because
the commits carry a date and time. The GitHub parts (the Squash and merge button, Rebase and merge, branch protection) cannot run here, the post only points to the documentation.
