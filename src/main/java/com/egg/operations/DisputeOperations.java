package com.egg.operations;

import com.egg.model.Dispute;
import com.egg.repository.DisputeRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DisputeOperations {

    private final DisputeRepository disputeRepository;
    private String disputeStatus = "OPEN";

    public DisputeOperations(DisputeRepository disputeRepository) {
        this.disputeRepository = disputeRepository;
    }

    public Boolean createDispute(String input) {
        if (input == null || input.trim().isEmpty()) {
            return false;
        }

        Dispute dispute = new Dispute();
        dispute.setReason(input.trim());
        dispute.setStatus("OPEN");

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