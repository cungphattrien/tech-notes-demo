#!/usr/bin/env bash
# Build a small Moc repository with a ready-made situation: two people edited the function deliveryFee.
# Run: bash build-conflict-repo.sh   (creates the folder moc-conflict next to this file; delete that folder and run again to start over)
set -euo pipefail

TARGET_DIR="moc-conflict"
[ -e "$TARGET_DIR" ] && { echo "The folder $TARGET_DIR already exists, delete it and run again."; exit 1; }

git init -q -b main "$TARGET_DIR"
cd "$TARGET_DIR"
git config user.name "You"
git config core.autocrlf false
git config user.email "you@example.com"
mkdir src

# --- Starting point: both people see this version -----------------------------------------------
cat > src/delivery-fee.ts <<'EOF'
// Delivery fee of the Moc shop.
export const DELIVERY_FEE = 15000;
export const FREE_FROM = 150000;

export function deliveryFee(cartTotal: number): number {
  return cartTotal >= FREE_FROM ? 0 : DELIVERY_FEE;
}
EOF
git add . && git commit -q -m "Add the deliveryFee function"

# --- YOUR branch: fee by distance (two consecutive commits edit the same function) ---------------
git switch -q -c feat/delivery-fee-by-km
cat > src/delivery-fee.ts <<'EOF'
// Delivery fee of the Moc shop.
export const DELIVERY_FEE = 15000;
export const FREE_FROM = 150000;

export function deliveryFee(cartTotal: number, km: number): number {
  if (cartTotal >= FREE_FROM) return 0;
  return DELIVERY_FEE + Math.max(0, km - 3) * 5000;
}
EOF
git commit -q -am "Delivery fee by distance"
cat > src/delivery-fee.ts <<'EOF'
// Delivery fee of the Moc shop.
export const DELIVERY_FEE = 15000;
export const FREE_FROM = 150000;

export function deliveryFee(cartTotal: number, km: number): number {
  if (cartTotal >= FREE_FROM) return 0;
  return DELIVERY_FEE + Math.max(0, Math.ceil(km) - 3) * 5000; // a fractional km is rounded up
}
EOF
git commit -q -am "Round fractional km up"

# --- Meanwhile, a colleague (Khoa) merged another change into main --------------------------------
git switch -q main
git config user.name "Khoa"
git config user.email "khoa@example.com"
cat > src/delivery-fee.ts <<'EOF'
// Delivery fee of the Moc shop.
export const DELIVERY_FEE = 15000;
export const FREE_FROM = 200000; // new promotion: free delivery from 200.000đ

export function deliveryFee(cartTotal: number): number {
  if (cartTotal <= 0) return 0; // an empty cart has no fee
  return cartTotal >= FREE_FROM ? 0 : DELIVERY_FEE;
}
EOF
git commit -q -am "Raise the free-delivery threshold to 200k, an empty cart has no fee"
git config user.name "You"
git config user.email "you@example.com"

echo "Built in $(pwd)"
git log --oneline --graph --all
