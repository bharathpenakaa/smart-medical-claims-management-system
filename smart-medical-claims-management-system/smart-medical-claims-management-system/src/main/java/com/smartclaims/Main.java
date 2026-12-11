package com.smartclaims;

import com.smartclaims.model.*;
import com.smartclaims.repository.ClaimRepository;
import com.smartclaims.repository.PolicyRepository;
import com.smartclaims.service.ClaimService;
import java.time.LocalDate;
import java.util.Map;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        PolicyRepository policies = new PolicyRepository();
        ClaimRepository claims = new ClaimRepository();
        seedPolicies(policies);
        ClaimService service = new ClaimService(claims, policies);

        if (args.length > 0 && args[0].equalsIgnoreCase("demo")) {
            runDemo(service);
            return;
        }
        runMenu(service, policies);
    }

    private static void seedPolicies(PolicyRepository repo) {
        int y = LocalDate.now().getYear();
        repo.save(new Policy("POL001", "Asha Rao", LocalDate.of(y, 1, 1), LocalDate.of(y, 12, 31), 100_000, 20));
        repo.save(new Policy("POL002", "Ravi Kumar", LocalDate.of(y, 1, 1), LocalDate.of(y, 12, 31), 30_000, 10));
        repo.save(new Policy("POL003", "Meena Iyer", LocalDate.of(y - 1, 1, 1), LocalDate.of(y - 1, 12, 31), 50_000, 15));
    }

    private static void runDemo(ClaimService s) {
        LocalDate today = LocalDate.now();
        System.out.println("=== Smart Medical Claims Management System - Demo ===\n");
        s.submitClaim("POL001", "PRV10", "J18.9", "99213", today.minusDays(5), 1_500);   // normal
        s.submitClaim("POL001", "PRV10", "J18.9", "99213", today.minusDays(5), 1_500);   // duplicate
        s.submitClaim("POL002", "PRV22", "I10", "93000", today.minusDays(10), 60_000);   // high amount + exhaust
        s.submitClaim("POL001", "PRV33", "M54.5", "97110", today.minusDays(120), 800);   // late filing
        s.submitClaim("POL003", "PRV44", "E11.9", "99214", today.minusDays(3), 900);     // expired policy
        s.submitClaim("POL999", "PRV55", "K21.9", "43239", today.minusDays(2), 2_000);   // unknown policy
        s.submitClaim("POL002", "PRV22", "I10", "93000", today.minusDays(4), 25_000);    // high amount
        printAll(s);
    }

    private static void printAll(ClaimService s) {
        System.out.println(String.format("%-8s %-8s %-8s %-8s %10s", "CLAIM", "POLICY", "PROVIDER", "PROC", "BILLED"));
        s.listClaims().forEach(c -> {
            System.out.println(c);
            c.getNotes().forEach(n -> System.out.println("      - " + n));
        });
        System.out.println("\nSummary: " + s.summary());
    }

    private static void runMenu(ClaimService s, PolicyRepository policies) {
        Scanner in = new Scanner(System.in);
        while (true) {
            System.out.println("\n--- Smart Medical Claims Management System ---");
            System.out.println("1. Submit claim      2. List claims     3. View claim");
            System.out.println("4. Review flagged    5. Mark paid       6. Summary");
            System.out.println("7. List policies     0. Exit");
            System.out.print("Choice: ");
            String ch = in.nextLine().trim();
            try {
                switch (ch) {
                    case "1" -> {
                        System.out.print("Policy ID: "); String pol = in.nextLine().trim();
                        System.out.print("Provider ID: "); String prv = in.nextLine().trim();
                        System.out.print("Diagnosis code: "); String dx = in.nextLine().trim();
                        System.out.print("Procedure code: "); String px = in.nextLine().trim();
                        System.out.print("Service date (YYYY-MM-DD): "); LocalDate d = LocalDate.parse(in.nextLine().trim());
                        System.out.print("Billed amount: "); double amt = Double.parseDouble(in.nextLine().trim());
                        Claim c = s.submitClaim(pol, prv, dx, px, d, amt);
                        System.out.println("\nResult: " + c);
                        c.getNotes().forEach(n -> System.out.println("   - " + n));
                    }
                    case "2" -> s.listClaims().forEach(System.out::println);
                    case "3" -> {
                        System.out.print("Claim ID: ");
                        s.getClaim(in.nextLine().trim()).ifPresentOrElse(c -> {
                            System.out.println(c);
                            c.getNotes().forEach(n -> System.out.println("   - " + n));
                        }, () -> System.out.println("Not found."));
                    }
                    case "4" -> {
                        System.out.print("Claim ID: "); String id = in.nextLine().trim();
                        System.out.print("(A)pprove or (R)eject: "); String a = in.nextLine().trim();
                        boolean ok = a.equalsIgnoreCase("A") ? s.approveFlaggedClaim(id) : s.rejectFlaggedClaim(id);
                        System.out.println(ok ? "Done." : "Claim not found or not flagged for review.");
                    }
                    case "5" -> {
                        System.out.print("Claim ID: ");
                        System.out.println(s.markPaid(in.nextLine().trim()) ? "Marked as PAID." : "Claim not found or not approved.");
                    }
                    case "6" -> {
                        for (Map.Entry<ClaimStatus, Long> e : s.summary().entrySet())
                            System.out.println(e.getKey() + ": " + e.getValue());
                    }
                    case "7" -> policies.findAll().forEach(p -> System.out.printf(
                            "%s  %-12s limit=%.0f used=%.2f copay=%.0f%%  %s to %s%n", p.getPolicyId(), p.getHolderName(),
                            p.getAnnualLimit(), p.getUsedAmount(), p.getCopayPercent(), p.getCoverageStart(), p.getCoverageEnd()));
                    case "0" -> { System.out.println("Goodbye."); return; }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}
