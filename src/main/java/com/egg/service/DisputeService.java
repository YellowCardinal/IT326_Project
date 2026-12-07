package com.egg.service;

import com.egg.model.Dispute;
import com.egg.model.Meeting;
import com.egg.model.Student;
import com.egg.model.Transaction;
import com.egg.operations.DisputeOperations;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class DisputeService {

    private final DisputeOperations disputeOperations;

    public DisputeService(DisputeOperations disputeOperations) {
        this.disputeOperations = disputeOperations;
    }

    public OpenDisputeResult openDispute(
            String transactionId, String studentEmail, String reason, String description) {
        if (transactionId == null || transactionId.isBlank()
                || studentEmail == null || studentEmail.isBlank()
                || reason == null || reason.isBlank() || reason.trim().length() > 200
                || description == null || description.isBlank()
                || description.trim().length() > 2000) {
            return new OpenDisputeResult(400, "Enter a reason and description for the dispute.");
        }

        Student student = disputeOperations.findStudentByEmail(studentEmail).orElse(null);
        if (student == null) {
            return new OpenDisputeResult(404, "Student account was not found.");
        }

        Transaction transaction = disputeOperations.findTransactionById(transactionId).orElse(null);
        if (transaction == null) {
            return new OpenDisputeResult(404, "Transaction was not found.");
        }
        if (student.getStudentId() == null
                || !student.getStudentId().equals(transaction.getBuyerId())) {
            return new OpenDisputeResult(403, "Only the buyer can open a dispute.");
        }

        String transactionStatus = transaction.getTransactionStatus();
        if (!("Pending".equalsIgnoreCase(transactionStatus)
                || "Completed".equalsIgnoreCase(transactionStatus))) {
            return new OpenDisputeResult(409, "This transaction cannot be disputed.");
        }

        Meeting meeting = disputeOperations.findMeetingByTransactionId(transactionId).orElse(null);
        if (meeting == null || meeting.getDateTime() == null) {
            return new OpenDisputeResult(409, "This transaction has no scheduled meeting time.");
        }
        if (meeting.getDateTime().isAfter(LocalDateTime.now())) {
            return new OpenDisputeResult(
                    409, "A dispute can only be opened after the scheduled meeting time.");
        }

        Dispute dispute = new Dispute();
        dispute.setTransactionId(transactionId.trim());
        dispute.setReason(reason.trim());
        dispute.setDescription(description.trim());

        if (!Boolean.TRUE.equals(disputeOperations.createDispute(dispute))) {
            return new OpenDisputeResult(409, "A dispute could not be opened for this transaction.");
        }
        return new OpenDisputeResult(201, "Dispute submitted successfully.");
    }

    public record OpenDisputeResult(int status, String message) { }
}
