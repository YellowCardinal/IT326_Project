package com.egg.service;

import com.egg.model.Dispute;
import com.egg.operations.DisputeOperations;
import org.springframework.stereotype.Service;

@Service
public class DisputeService {

    private final DisputeOperations disputeOperations;

    public DisputeService(DisputeOperations disputeOperations) {
        this.disputeOperations = disputeOperations;
    }

    public boolean validateDispute(Dispute dispute) {
        if (dispute == null) {
            return false;
        }
        if (dispute.getTransactionId() == null || dispute.getTransactionId().trim().isEmpty()) {
            return false;
        }
        if (dispute.getReason() == null || dispute.getReason().trim().isEmpty()) {
            return false;
        }
        if (dispute.getDescription() == null || dispute.getDescription().trim().isEmpty()) {
            return false;
        }

        Boolean created = disputeOperations.createDispute(dispute);
        return Boolean.TRUE.equals(created);
    }
}
