package com.example.digitalevidencesystem.model;

public class AuditLog {
    private String actionType;   // Upload or Verify
    private String caseId;
    private String evidenceId;
    private String timestamp;

    public AuditLog(String actionType, String caseId, String evidenceId, String timestamp) {
        this.actionType = actionType;
        this.caseId = caseId;
        this.evidenceId = evidenceId;
        this.timestamp = timestamp;
    }

    public String getActionType() { return actionType; }
    public String getCaseId() { return caseId; }
    public String getEvidenceId() { return evidenceId; }
    public String getTimestamp() { return timestamp; }
}