package com.egg.operations;

import com.egg.model.Dispute;
import com.egg.model.Meeting;
import com.egg.model.Student;
import com.egg.model.Transaction;
import com.egg.repository.DisputeRepository;
import com.egg.repository.StudentRepository;
import com.egg.repository.TransactionRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class DisputeOperations {

    private final DisputeRepository disputeRepository;
    private final StudentRepository studentRepository;
    private final TransactionRepository transactionRepository;
    private String disputeStatus = "OPEN";

    public DisputeOperations(
            DisputeRepository disputeRepository,
            StudentRepository studentRepository,
            TransactionRepository transactionRepository) {
        this.disputeRepository = disputeRepository;
        this.studentRepository = studentRepository;
        this.transactionRepository = transactionRepository;
    }

    public Optional<Student> findStudentByEmail(String email) {
        return studentRepository.findByEmail(email);
    }

    public Optional<Transaction> findTransactionById(String transactionId) {
        return transactionRepository.findById(transactionId);
    }

    public Optional<Meeting> findMeetingByTransactionId(String transactionId) {
        return transactionRepository.findMeetingByTransactionId(transactionId);
    }

    public Boolean createDispute(Dispute dispute) {
        if (dispute == null
                || dispute.getTransactionId() == null
                || dispute.getTransactionId().trim().isEmpty()
                || dispute.getReason() == null || dispute.getReason().trim().isEmpty()
                || dispute.getDescription() == null || dispute.getDescription().trim().isEmpty()) {
            return false;
        }

        Transaction transaction = transactionRepository
                .findById(dispute.getTransactionId()).orElse(null);
        if (transaction == null
                || !("Pending".equalsIgnoreCase(transaction.getTransactionStatus())
                        || "Completed".equalsIgnoreCase(transaction.getTransactionStatus()))) {
            return false;
        }

        dispute.setReason(dispute.getReason().trim());
        dispute.setDescription(dispute.getDescription().trim());
        dispute.setStatus("OPEN");
        dispute.setResolution("");

        Dispute saved = disputeRepository.save(dispute);
        if (saved == null) {
            return false;
        }

        if (!transactionRepository.updateTransactionStatus(
                dispute.getTransactionId(), "Disputed")) {
            if (saved.getDisputeId() != null) {
                disputeRepository.deleteById(saved.getDisputeId());
            }
            return false;
        }

        this.disputeStatus = saved.getStatus();
        return true;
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
