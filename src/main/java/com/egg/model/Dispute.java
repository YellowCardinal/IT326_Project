package com.egg.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "disputes")
public class Dispute {

    @Id
    private String disputeId;
    private String transactionId;
    private String reason;
    private String description;
    private String status;
    private String resolution;

    public String getDisputeId() { return disputeId; }
    public String getTransactionId() { return transactionId; }
    public String getReason() { return reason; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public String getResolution() { return resolution; }

    public void setDisputeId(String disputeId) { this.disputeId = disputeId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    public void setReason(String reason) { this.reason = reason; }
    public void setDescription(String description) { this.description = description; }
    public void setStatus(String status) { this.status = status; }
    public void setResolution(String resolution) { this.resolution = resolution; }
}
