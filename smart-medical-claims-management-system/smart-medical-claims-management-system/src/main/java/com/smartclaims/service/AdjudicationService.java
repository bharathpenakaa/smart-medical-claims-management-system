package com.smartclaims.service;

import com.smartclaims.model.Claim;
import com.smartclaims.model.ClaimStatus;
import com.smartclaims.model.Policy;

/** Decides the outcome of a validated claim and calculates the payable amount. */
public class AdjudicationService {

    public void adjudicate(Claim claim, Policy policy) {
        if (claim.getRiskScore() >= RiskScoringService.REVIEW_THRESHOLD) {
            claim.setStatus(ClaimStatus.FLAGGED_FOR_REVIEW);
            claim.addNote("Sent for manual review (risk score " + claim.getRiskScore() + ")");
            return;
        }

        double afterCopay = claim.getBilledAmount() * (1 - policy.getCopayPercent() / 100.0);
        double payable = Math.min(afterCopay, policy.getRemainingLimit());
        payable = Math.round(payable * 100.0) / 100.0;

        if (payable <= 0) {
            claim.setStatus(ClaimStatus.REJECTED);
            claim.addNote("Annual coverage limit exhausted");
            return;
        }

        claim.setApprovedAmount(payable);
        claim.setStatus(ClaimStatus.APPROVED);
        policy.addUsage(payable);
        claim.addNote(String.format("Approved %.2f (copay %.0f%%, remaining limit %.2f)",
                payable, policy.getCopayPercent(), policy.getRemainingLimit()));
    }
}
