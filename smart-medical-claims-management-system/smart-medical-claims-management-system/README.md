# Smart Medical Claims Management System (Base Project)

A simple, dependency-free Java 17+ project that models the core lifecycle of a medical insurance claim:

**Submit -> Validate -> Risk Score -> Adjudicate -> Manual Review -> Pay**

## Features
- Policy and claim management (in-memory repositories)
- Rule-based validation: missing fields, unknown policy, coverage period, future service date,
  90-day timely filing, duplicate detection
- Explainable risk scoring (0-100): high amounts, weekend service, repeated provider claims,
  multiple claims on the same date
- Adjudication: copay calculation, annual limit enforcement, auto-flag for manual review (risk >= 60)
- Reviewer actions (approve/reject flagged claims) and payment marking
- Console menu + automated demo + dependency-free tests

## Project structure
```
src/main/java/com/smartclaims/
  Main.java                      CLI menu and demo
  model/                         Claim, Policy, ClaimStatus
  repository/                    ClaimRepository, PolicyRepository (in-memory)
  service/                       ValidationService, RiskScoringService,
                                 AdjudicationService, ClaimService
  util/IdGenerator.java
src/test/java/com/smartclaims/ClaimServiceTest.java
```

## Run
Requires JDK 17 or newer.
```
./run.sh demo      # Linux/macOS: automated demo (run.bat demo on Windows)
./run.sh           # interactive menu
./run-tests.sh     # run tests
```
Sample policies: POL001, POL002 (active), POL003 (expired).

## Extending
- Replace in-memory repositories with JDBC/JPA (PostgreSQL/MySQL)
- Wrap `ClaimService` with Spring Boot REST controllers
- Replace `RiskScoringService` with an ML model
- Add EDI 837/835 parsing and denial-reason classification
