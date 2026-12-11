package com.smartclaims.model;

import java.time.LocalDate;

public class Policy {
    private final String policyId;
    private final String holderName;
    private final LocalDate coverageStart;
    private final LocalDate coverageEnd;
    private final double annualLimit;
    private final double copayPercent; // patient share, e.g. 20 = patient pays 20%
    private double usedAmount;

    public Policy(String policyId, String holderName, LocalDate coverageStart, LocalDate coverageEnd,
                  double annualLimit, double copayPercent) {
        this.policyId = policyId;
        this.holderName = holderName;
        this.coverageStart = coverageStart;
        this.coverageEnd = coverageEnd;
        this.annualLimit = annualLimit;
        this.copayPercent = copayPercent;
    }

    public String getPolicyId() { return policyId; }
    public String getHolderName() { return holderName; }
    public LocalDate getCoverageStart() { return coverageStart; }
    public LocalDate getCoverageEnd() { return coverageEnd; }
    public double getAnnualLimit() { return annualLimit; }
    public double getCopayPercent() { return copayPercent; }
    public double getUsedAmount() { return usedAmount; }
    public double getRemainingLimit() { return Math.max(0, annualLimit - usedAmount); }
    public void addUsage(double amount) { this.usedAmount += amount; }

    public boolean covers(LocalDate date) {
        return !date.isBefore(coverageStart) && !date.isAfter(coverageEnd);
    }
}
