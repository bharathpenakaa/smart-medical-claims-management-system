package com.smartclaims.service;

import com.smartclaims.model.Claim;
import com.smartclaims.model.Policy;
import com.smartclaims.repository.ClaimRepository;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/** Rule-based validation: returns a list of errors (empty = claim is valid). */
public class ValidationService {
    public static final int TIMELY_FILING_DAYS = 90;
    private final ClaimRepository claimRepo;

    public ValidationService(ClaimRepository claimRepo) { this.claimRepo = claimRepo; }

    public List<String> validate(Claim c, Policy policy) {
        List<String> errors = new ArrayList<>();

        if (isBlank(c.getProviderId())) errors.add("Missing provider ID");
        if (isBlank(c.getDiagnosisCode())) errors.add("Missing diagnosis code");
        if (isBlank(c.getProcedureCode())) errors.add("Missing procedure code");
        if (c.getBilledAmount() <= 0) errors.add("Billed amount must be greater than zero");

        if (policy == null) {
            errors.add("Policy not found: " + c.getPolicyId());
            return errors;
        }
        if (!policy.covers(c.getServiceDate()))
            errors.add("Service date " + c.getServiceDate() + " is outside policy coverage period");

        if (c.getServiceDate().isAfter(c.getSubmittedDate()))
            errors.add("Service date is in the future relative to submission date");

        long days = ChronoUnit.DAYS.between(c.getServiceDate(), c.getSubmittedDate());
        if (days > TIMELY_FILING_DAYS)
            errors.add("Timely filing limit exceeded (" + days + " days > " + TIMELY_FILING_DAYS + ")");

        boolean duplicate = claimRepo.findAll().stream().anyMatch(o ->
                !o.getClaimId().equals(c.getClaimId())
                        && o.getPolicyId().equals(c.getPolicyId())
                        && o.getProviderId().equals(c.getProviderId())
                        && o.getProcedureCode().equals(c.getProcedureCode())
                        && o.getServiceDate().equals(c.getServiceDate())
                        && o.getBilledAmount() == c.getBilledAmount());
        if (duplicate) errors.add("Possible duplicate claim");

        return errors;
    }

    private boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
}
