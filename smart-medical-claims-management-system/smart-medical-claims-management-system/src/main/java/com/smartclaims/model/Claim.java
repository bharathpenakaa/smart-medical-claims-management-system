package com.smartclaims.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Claim {
    private final String claimId;
    private final String policyId;
    private final String providerId;
    private final String diagnosisCode;
    private final String procedureCode;
    private final LocalDate serviceDate;
    private final LocalDate submittedDate;
    private final double billedAmount;

    private ClaimStatus status = ClaimStatus.SUBMITTED;
    private double approvedAmount;
    private int riskScore;
    private final List<String> notes = new ArrayList<>();

    public Claim(String claimId, String policyId, String providerId, String diagnosisCode,
                 String procedureCode, LocalDate serviceDate, LocalDate submittedDate, double billedAmount) {
        this.claimId = claimId;
        this.policyId = policyId;
        this.providerId = providerId;
        this.diagnosisCode = diagnosisCode;
        this.procedureCode = procedureCode;
        this.serviceDate = serviceDate;
        this.submittedDate = submittedDate;
        this.billedAmount = billedAmount;
    }

    public String getClaimId() { return claimId; }
    public String getPolicyId() { return policyId; }
    public String getProviderId() { return providerId; }
    public String getDiagnosisCode() { return diagnosisCode; }
    public String getProcedureCode() { return procedureCode; }
    public LocalDate getServiceDate() { return serviceDate; }
    public LocalDate getSubmittedDate() { return submittedDate; }
    public double getBilledAmount() { return billedAmount; }
    public ClaimStatus getStatus() { return status; }
    public void setStatus(ClaimStatus status) { this.status = status; }
    public double getApprovedAmount() { return approvedAmount; }
    public void setApprovedAmount(double approvedAmount) { this.approvedAmount = approvedAmount; }
    public int getRiskScore() { return riskScore; }
    public void setRiskScore(int riskScore) { this.riskScore = riskScore; }
    public List<String> getNotes() { return notes; }
    public void addNote(String note) { notes.add(note); }

    @Override
    public String toString() {
        return String.format("%-8s %-8s %-8s %-8s %10.2f  risk=%-3d %-18s approved=%.2f",
                claimId, policyId, providerId, procedureCode, billedAmount, riskScore, status, approvedAmount);
    }
}
