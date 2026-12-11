// Compare the options in the first year: total gross salary and the estimated take-home salary of each month after probation.
// Run: node compare-offers.ts
export type Option = { name: string; officialSalary: number; probationPercent: number; probationMonths: number };

export const EMPLOYEE_INSURANCE_RATE = 0.105; // 8% social insurance + 1.5% health insurance + 1% unemployment insurance
export const PERSONAL_DEDUCTION = 15_500_000; // per month, from the 2026 tax period

// Gross salary of the first 12 months: the probation months get a percentage of the salary, the other months get the full salary.
export function firstYearTotal(option: Option): number {
  const probationSalary = Math.round((option.officialSalary * option.probationPercent) / 100);
  return probationSalary * option.probationMonths + option.officialSalary * (12 - option.probationMonths);
}

// Estimated take-home salary of one official month. It can only be computed when the taxable income is not positive (no personal income tax to pay);
// if the salary is higher, the function refuses instead of guessing the tax brackets.
export function estimatedTakeHome(grossSalary: number): number {
  const insurance = Math.round(grossSalary * EMPLOYEE_INSURANCE_RATE);
  if (grossSalary - insurance - PERSONAL_DEDUCTION > 0) throw new Error(`A salary of ${grossSalary} dong may owe personal income tax: outside the scope of this function`);
  return grossSalary - insurance;
}

const million = (dong: number) => `${(dong / 1_000_000).toLocaleString("en-US", { maximumFractionDigits: 2 })} million`;

if (import.meta.main) {
  const original: Option = { name: "The original letter", officialSalary: 10_000_000, probationPercent: 85, probationMonths: 2 };
  const options: Option[] = [
    original,
    { ...original, name: "Only raise the probation salary to 100%", probationPercent: 100 },
    { ...original, name: "Minh's proposal", officialSalary: 12_000_000, probationPercent: 100 },
    { ...original, name: "Both sides meet in the middle", officialSalary: 11_000_000, probationPercent: 90 },
  ];
  const originalTotal = firstYearTotal(original);
  for (const option of options) {
    const total = firstYearTotal(option);
    const difference = total === originalTotal ? "" : `, ${million(total - originalTotal)} more than the original letter`;
    console.log(`${option.name}: ${million(option.officialSalary)}/month, probation ${option.probationPercent}% → total of 12 months ${million(total)}${difference}; take-home ~${million(estimatedTakeHome(option.officialSalary))}/month after probation`);
  }
}
