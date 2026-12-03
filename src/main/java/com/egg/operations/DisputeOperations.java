package com.egg.operations;

import com.egg.model.Dispute;
import com.egg.repository.DisputeRepository;
import com.egg.repository.TransactionRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DisputeOperations {

    private final DisputeRepository disputeRepository;
    private final TransactionRepository transactionRepository;
    private String disputeStatus = "OPEN";

    public DisputeOperations(
            DisputeRepository disputeRepository, TransactionRepository transactionRepository) {
        this.disputeRepository = disputeRepository;
        this.transactionRepository = transactionRepository;
    }

    public Boolean createDispute(Dispute dispute) {
        if (dispute == null
                || dispute.getTransactionId() == null
                || dispute.getTransactionId().trim().isEmpty()
                || dispute.getReason() == null || dispute.getReason().trim().isEmpty()
                || dispute.getDescription() == null || dispute.getDescription().trim().isEmpty()
                || transactionRepository.findById(dispute.getTransactionId()).isEmpty()) {
            return false;
        }

        dispute.setReason(dispute.getReason().trim());
        dispute.setDescription(dispute.getDescription().trim());
        dispute.setStatus("OPEN");
        dispute.setResolution("");

        Dispute saved = disputeRepository.save(dispute);
        if (saved != null) {
            this.disputeStatus = saved.getStatus();
            return true;
        }
        return false;
    }

    public Boolean updateStatus(String input) {
        if (input == null || input.trim().isEmpty()) {
            return false;
        }

        List<Dispute> disputes = disputeRepository.findAll();
        if (disputes == null || disputes.isEmpty()) {
            return false;
        }

        Dispute target = disputes.get(disputes.size() - 1);
        target.setStatus(input.trim());
        disputeRepository.save(target);
        this.disputeStatus = target.getStatus();
        return true;
    }

    public Boolean resolveDispute(String input) {
        if (input == null || input.trim().isEmpty()) {
            return false;
        }

        List<Dispute> disputes = disputeRepository.findAll();
        if (disputes == null || disputes.isEmpty()) {
            return false;
        }

        Dispute target = disputes.get(disputes.size() - 1);
        target.setResolution(input.trim());
        target.setStatus("RESOLVED");
        disputeRepository.save(target);
        this.disputeStatus = "RESOLVED";
        return true;
    }

    public String getDisputeStatus() {
        return this.disputeStatus;
    }
}
