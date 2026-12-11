package com.smartclaims.service;

import com.smartclaims.model.Claim;
import com.smartclaims.repository.ClaimRepository;
import java.time.DayOfWeek;

/** Simple explainable fraud/risk scoring (0-100). Replace with an ML model later. */
public class RiskScoringService {
    public static final int REVIEW_THRESHOLD = 60;
    private final ClaimRepository claimRepo;

    public RiskScoringService(ClaimRepository claimRepo) { this.claimRepo = claimRepo; }

    public int score(Claim c) {
        int score = 0;

        if (c.getBilledAmount() > 50_000) { score += 60; c.addNote("Risk +60: very high billed amount"); }
        else if (c.getBilledAmount() > 20_000) { score += 30; c.addNote("Risk +30: high billed amount"); }

        DayOfWeek d = c.getServiceDate().getDayOfWeek();
        if (d == DayOfWeek.SATURDAY || d == DayOfWeek.SUNDAY) {
            score += 10; c.addNote("Risk +10: weekend service");
        }

        long sameProviderSamePolicy = claimRepo.findAll().stream()
                .filter(o -> !o.getClaimId().equals(c.getClaimId()))
                .filter(o -> o.getPolicyId().equals(c.getPolicyId()) && o.getProviderId().equals(c.getProviderId()))
                .count();
        if (sameProviderSamePolicy >= 3) { score += 25; c.addNote("Risk +25: repeated claims from same provider"); }

        long sameDay = claimRepo.findAll().stream()
                .filter(o -> !o.getClaimId().equals(c.getClaimId()))
                .filter(o -> o.getPolicyId().equals(c.getPolicyId()) && o.getServiceDate().equals(c.getServiceDate()))
                .count();
        if (sameDay >= 1) { score += 30; c.addNote("Risk +30: multiple claims for same service date"); }

        return Math.min(100, score);
    }
}
