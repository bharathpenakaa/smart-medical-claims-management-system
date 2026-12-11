package com.smartclaims;

import com.smartclaims.model.*;
import com.smartclaims.repository.*;
import com.smartclaims.service.ClaimService;
import java.time.LocalDate;

/** Dependency-free tests (no JUnit needed). Run with ./run-tests.sh */
public class ClaimServiceTest {
    static int failures = 0;

    static void check(String name, boolean cond) {
        System.out.println((cond ? "PASS " : "FAIL ") + name);
        if (!cond) failures++;
    }

    public static void main(String[] args) {
        int y = LocalDate.now().getYear();
        PolicyRepository pr = new PolicyRepository();
        pr.save(new Policy("P1", "Test", LocalDate.of(y, 1, 1), LocalDate.of(y, 12, 31), 10_000, 20));
        ClaimService s = new ClaimService(new ClaimRepository(), pr);
        LocalDate d = LocalDate.now().minusDays(2);

        Claim a = s.submitClaim("P1", "PRV1", "I10", "99213", d, 1000);
        check("normal claim approved", a.getStatus() == ClaimStatus.APPROVED);
        check("copay applied (800)", a.getApprovedAmount() == 800.0);

        Claim dup = s.submitClaim("P1", "PRV1", "I10", "99213", d, 1000);
        check("duplicate rejected", dup.getStatus() == ClaimStatus.REJECTED);

        Claim late = s.submitClaim("P1", "PRV2", "I10", "99213", LocalDate.now().minusDays(200), 500);
        check("late filing rejected", late.getStatus() == ClaimStatus.REJECTED);

        Claim unknown = s.submitClaim("NOPE", "PRV2", "I10", "99213", d, 500);
        check("unknown policy rejected", unknown.getStatus() == ClaimStatus.REJECTED);

        Claim big = s.submitClaim("P1", "PRV3", "I10", "99215", d.minusDays(1), 60_000);
        check("high-amount claim flagged", big.getStatus() == ClaimStatus.FLAGGED_FOR_REVIEW);

        check("flagged claim can be approved", s.approveFlaggedClaim(big.getClaimId()));
        check("approved claim can be paid", s.markPaid(big.getClaimId()));

        System.out.println(failures == 0 ? "\nAll tests passed." : "\n" + failures + " test(s) failed.");
        System.exit(failures == 0 ? 0 : 1);
    }
}
