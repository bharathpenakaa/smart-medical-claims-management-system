package com.smartclaims.service;

import com.smartclaims.model.*;
import com.smartclaims.repository.ClaimRepository;
import com.smartclaims.repository.PolicyRepository;
import com.smartclaims.util.IdGenerator;
import java.time.LocalDate;
import java.util.*;

/** Orchestrates the claim lifecycle: submit -> validate -> score -> adjudicate -> pay. */
public class ClaimService {
    private final ClaimRepository claimRepo;
    private final PolicyRepository policyRepo;
    private final ValidationService validation;
    private final RiskScoringService risk;
    private final AdjudicationService adjudication = new AdjudicationService();

    public ClaimService(ClaimRepository claimRepo, PolicyRepository policyRepo) {
        this.claimRepo = claimRepo;
        this.policyRepo = policyRepo;
        this.validation = new ValidationService(claimRepo);
        this.risk = new RiskScoringService(claimRepo);
    }

    public Claim submitClaim(String policyId, String providerId, String diagnosis, String procedure,
                             LocalDate serviceDate, double amount) {
        Claim c = new Claim(IdGenerator.nextClaimId(), policyId, providerId, diagnosis, procedure,
                serviceDate, LocalDate.now(), amount);
        return process(c);
    }

    /** Variant used by demo/tests so the submission date is controllable. */
    public Claim submitClaim(Claim c) { return process(c); }

    private Claim process(Claim c) {
        Policy policy = policyRepo.findById(c.getPolicyId()).orElse(null);
        List<String> errors = validation.validate(c, policy);
        if (!errors.isEmpty()) {
            c.setStatus(ClaimStatus.REJECTED);
            errors.forEach(e -> c.addNote("Validation: " + e));
            claimRepo.save(c);
            return c;
        }
        c.setRiskScore(risk.score(c));
        adjudication.adjudicate(c, policy);
        claimRepo.save(c);
        return c;
    }

    public boolean approveFlaggedClaim(String claimId) {
        Claim c = claimRepo.findById(claimId).orElse(null);
        if (c == null || c.getStatus() != ClaimStatus.FLAGGED_FOR_REVIEW) return false;
        Policy p = policyRepo.findById(c.getPolicyId()).orElseThrow();
        double payable = Math.min(c.getBilledAmount() * (1 - p.getCopayPercent() / 100.0), p.getRemainingLimit());
        payable = Math.round(payable * 100.0) / 100.0;
        c.setApprovedAmount(payable);
        c.setStatus(payable > 0 ? ClaimStatus.APPROVED : ClaimStatus.REJECTED);
        p.addUsage(payable);
        c.addNote("Manually approved by reviewer");
        return true;
    }

    public boolean rejectFlaggedClaim(String claimId) {
        Claim c = claimRepo.findById(claimId).orElse(null);
        if (c == null || c.getStatus() != ClaimStatus.FLAGGED_FOR_REVIEW) return false;
        c.setStatus(ClaimStatus.REJECTED);
        c.addNote("Manually rejected by reviewer");
        return true;
    }

    public boolean markPaid(String claimId) {
        Claim c = claimRepo.findById(claimId).orElse(null);
        if (c == null || c.getStatus() != ClaimStatus.APPROVED) return false;
        c.setStatus(ClaimStatus.PAID);
        c.addNote("Payment issued");
        return true;
    }

    public Optional<Claim> getClaim(String id) { return claimRepo.findById(id); }
    public List<Claim> listClaims() { return claimRepo.findAll(); }

    public Map<ClaimStatus, Long> summary() {
        Map<ClaimStatus, Long> m = new EnumMap<>(ClaimStatus.class);
        for (ClaimStatus s : ClaimStatus.values()) m.put(s, 0L);
        for (Claim c : claimRepo.findAll()) m.merge(c.getStatus(), 1L, Long::sum);
        return m;
    }
}
