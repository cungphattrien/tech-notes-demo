#!/usr/bin/env bash
# Simulates a team of two (An and Binh) on one origin repo (origin.git). No GitHub needed: origin is a folder.
# Every command is printed with a $ and then comes the real output.
export GIT_EDITOR=true
git config --global init.defaultBranch main
git config --global advice.detachedHead false
git config --global advice.skippedCherryPicks false

run() { echo "\$ $*"; eval "$@" 2>&1; echo; }
section() { echo; echo "################ $*"; }

rm -rf ~/workspace; mkdir ~/workspace; cd ~/workspace

section "0. Preparation: the origin repo and An's copy"
run "git --version"
git init -q --bare origin.git
git clone -q origin.git an 2>/dev/null; cd an
git config user.name "An"; git config user.email "an@example.com"
mkdir src
printf '# order-api\n\nCalculates the total of an order of the Moc shop.\n' > README.md
cat > src/Order.java <<'EOS'
public class Order {

    static long calculateTotal(long itemPrice, int quantity) {
        return itemPrice * quantity;
    }
}
EOS
git add . && git commit -q -m "Initial commit: calculate the order total" && git push -q origin main 2>&1
cd ..
git clone -q origin.git binh 2>/dev/null
git -C binh config user.name "Binh"; git -C binh config user.email "binh@example.com"

section "1. Binh builds the delivery fee feature on his own branch and pushes it"
cd binh
run "git switch -c feat/delivery-fee"
cat > src/Order.java <<'EOS'
public class Order {

    static long calculateTotal(long itemPrice, int quantity, long deliveryFee) {
        return itemPrice * quantity + deliveryFee;
    }
}
EOS
git commit -q -am "Add the delivery fee to the total"
run "git push -q -u origin feat/delivery-fee"
cd ..

section "2. An builds the discount feature, two commits, also on his own branch"
cd an
run "git switch -c feat/discount"
cat > src/Order.java <<'EOS'
public class Order {

    static long calculateTotal(long itemPrice, int quantity, int discountPercent) {
        return itemPrice * quantity * (100 - discountPercent) / 100;
    }
}
EOS
git commit -q -am "Add the discount percent parameter"
printf 'Discount: the parameter discountPercent goes from 0 to 100.\n' >> README.md
git commit -q -am "Note how to use the discount in the README"
run "git push -q -u origin feat/discount"
run "git log --oneline --graph --all"
cd ..

section "3. Binh's pull request is merged first (simulates the Merge button on GitHub with a third copy)"
git clone -q origin.git github 2>/dev/null; cd github
git config user.name "GitHub"; git config user.email "noreply@example.com"
git merge -q --no-ff origin/feat/delivery-fee -m "Merge pull request #1 from binh/feat/delivery-fee"
git push -q origin main 2>&1
cd ..

section "4. An updates his branch from main. Way 1: merge main into the branch"
cd an
run "git fetch -q origin"
run "git switch -c discount-merge feat/discount"
run "git merge origin/main || true"
run "cat src/Order.java"
cat > src/Order.java <<'EOS'
public class Order {

    static long calculateTotal(long itemPrice, int quantity, int discountPercent, long deliveryFee) {
        return itemPrice * quantity * (100 - discountPercent) / 100 + deliveryFee;
    }
}
EOS
run "git add src/Order.java && git commit -q --no-edit"
run "git log --oneline --graph"

section "5. Way 2: rebase the branch onto main (start again from the original feat/discount branch)"
run "git switch feat/discount"
run "git rebase origin/main || true"
cat > src/Order.java <<'EOS'
public class Order {

    static long calculateTotal(long itemPrice, int quantity, int discountPercent, long deliveryFee) {
        return itemPrice * quantity * (100 - discountPercent) / 100 + deliveryFee;
    }
}
EOS
run "git add src/Order.java && git rebase --continue"
run "git log --oneline --graph"

section "6. After the rebase the history of the branch changed, so a normal push is rejected"
run "git push origin feat/discount || true"
run "git push --force-with-lease origin feat/discount"

section "7. Squash: put the whole branch into one commit on main (the Squash and merge button does this on the GitHub side)"
run "git switch -c discount-squash origin/main"
run "git merge --squash feat/discount"
run "git commit -q -m 'Add the discount to orders (#2)'"
run "git log --oneline --graph"
cd ..

section "8. --force-with-lease protects the commits of other people"
cd binh
run "git fetch -q origin && git switch -c review origin/feat/discount"
printf '// Binh comments: we should check discountPercent is between 0 and 100\n' >> src/Order.java
git commit -q -am "Binh adds a review note"
run "git push -q origin review:feat/discount"
cd ../an
run "git switch feat/discount"
run "git commit -q --amend -m 'Note how to use the discount in the README (reworded)'"
run "git push --force-with-lease origin feat/discount || true"
