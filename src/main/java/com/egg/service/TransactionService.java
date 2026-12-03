package com.egg.service;

import com.egg.model.Meeting;
import com.egg.model.Student;
import com.egg.model.Transaction;
import com.egg.repository.StudentRepository;
import com.egg.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class TransactionService {
    private static final String PENDING = "Pending";
    private static final String COMPLETED = "Completed";

    private final TransactionRepository transactionRepository;
    private final StudentRepository studentRepository;

    public TransactionService(
            TransactionRepository transactionRepository, StudentRepository studentRepository) {
        this.transactionRepository = transactionRepository;
        this.studentRepository = studentRepository;
    }

    /** All purchases made by the student with this email, with book and meeting details. */
    public List<TransactionRow> getTransactionsForBuyer(String email) {
        if (email == null) return List.of();
        return findStudentId(email)
                .map(this::rowsFor)
                .orElse(List.of());
    }

    /** Marks the transaction as picked up, but only if this student is its buyer. */
    public boolean confirmPickup(String transactionId, String email) {
        if (transactionId == null || email == null) return false;

        Optional<String> buyerId = findStudentId(email);
        if (buyerId.isEmpty()) return false;

        Optional<Transaction> found = transactionRepository.findById(transactionId);
        if (found.isEmpty()) return false;

        Transaction transaction = found.get();
        if (!buyerId.get().equals(transaction.getBuyerId())) return false;   // not their purchase
        if (!PENDING.equals(transaction.getTransactionStatus())) return false; // only Pending can be confirmed

        return transactionRepository.updateTransactionStatus(transactionId, COMPLETED);
    }

    // The session only stores the email, but transactions store the buyer's id
    private Optional<String> findStudentId(String email) {
        return studentRepository.findByEmail(email).map(Student::getStudentId);
    }

    private List<TransactionRow> rowsFor(String buyerId) {
        List<TransactionRow> rows = new ArrayList<>();
        for (Transaction t : transactionRepository.findByBuyerId(buyerId)) {
            String title = transactionRepository.findBookTitle(t.getBookId())
                    .orElse("Unknown book");
            Meeting meeting = transactionRepository
                    .findMeetingByTransactionId(t.getTransactionId())
                    .orElse(null);

            // Spring reads the stored UTC date as a LocalDateTime in the server's time zone,
            // so converting back with the same zone recovers the exact moment in time.
            Instant meetingTime = (meeting == null || meeting.getDateTime() == null)
                    ? null
                    : meeting.getDateTime().atZone(ZoneId.systemDefault()).toInstant();

            rows.add(new TransactionRow(
                    t.getTransactionId(),
                    title,
                    t.getAmount() == null ? 0.0 : t.getAmount(),
                    meeting == null ? null : meeting.getLocation(),
                    meetingTime,
                    t.getPaymentStatus(),
                    t.getTransactionStatus()));
        }
        return rows;
    }

    // One table row. Field names match what view-transaction.html reads from the JSON.
    public record TransactionRow(
            String transactionId,
            String bookTitle,
            double amount,
            String meetingLocation,
            Instant meetingTime,
            String paymentStatus,
            String transactionStatus) { }
}
