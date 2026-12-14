#!/usr/bin/env bash
# Which workflow runs may assume the deploy role? This applies the "sub" condition of trust-policy-github.json to the subject
# claims GitHub puts in the OIDC token. It re-implements the matching of IAM's StringEquals / StringLike for this one condition
# (a plain comparison, and * and ? wildcards), it does NOT call AWS. Run: bash check-trust.sh
set -u
cd "$(dirname "$0")"
policy_sub=$(sed -n 's/.*"token.actions.githubusercontent.com:sub": "\([^"]*\)".*/\1/p' trust-policy-github.json)
echo "pattern in the trust policy: $policy_sub"
echo

check() {   # check "<description>" "<sub claim>" "<pattern>"
  if [[ "$2" == $3 ]]; then verdict=ALLOWED; else verdict=denied; fi
  printf '%-8s %-55s %s\n' "$verdict" "$2" "($1)"
}

echo "--- with the exact pattern above ---"
check "push to main of this repo"                   "repo:moc-shop/order-api:ref:refs/heads/main"          "$policy_sub"
check "push to another branch"                      "repo:moc-shop/order-api:ref:refs/heads/feat/new-menu" "$policy_sub"
check "pull request in this repo"                   "repo:moc-shop/order-api:pull_request"                 "$policy_sub"
check "another repo of the same organisation"       "repo:moc-shop/other-repo:ref:refs/heads/main"         "$policy_sub"
check "a repo with a similar owner name"            "repo:moc-shop-evil/order-api:ref:refs/heads/main"     "$policy_sub"
check "job that declares environment: production"   "repo:moc-shop/order-api:environment:production"       "$policy_sub"
check "repo created after 2026-07-15 (immutable id)" "repo:moc-shop@123456/order-api@456789:ref:refs/heads/main" "$policy_sub"

echo
echo "--- a pattern that is too wide: repo:moc-shop/order-api:* (StringLike) ---"
wide='repo:moc-shop/order-api:*'
check "push to main"                                "repo:moc-shop/order-api:ref:refs/heads/main"          "$wide"
check "push to another branch"                      "repo:moc-shop/order-api:ref:refs/heads/feat/new-menu" "$wide"
check "pull request in this repo"                   "repo:moc-shop/order-api:pull_request"                 "$wide"
check "another repo of the same organisation"       "repo:moc-shop/other-repo:ref:refs/heads/main"         "$wide"
