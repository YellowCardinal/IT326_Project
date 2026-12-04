package com.egg.service;

import com.egg.model.Meeting;
import com.egg.model.Student;
import com.egg.model.Transaction;
import com.egg.repository.StudentRepository;
import com.egg.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import com.egg.repository.BookRepository;
import java.util.UUID;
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
    private final BookRepository bookRepository;

    public TransactionService(
            TransactionRepository transactionRepository, StudentRepository studentRepository, BookRepository bookRepository) {
        this.transactionRepository = transactionRepository;
        this.studentRepository = studentRepository;
        this.bookRepository = bookRepository;
    }

    /** Simulates payment and records a book purchase. */
    public boolean payForBook(String bookId, String buyerEmail) {

        if (bookId == null || bookId.isBlank()
                || buyerEmail == null || buyerEmail.isBlank()) {
            return false;
        }

        // Find the student making the purchase.
        Optional<Student> buyer = studentRepository.findByEmail(buyerEmail);
        if (buyer.isEmpty()) return false;

        // Find the book and verify that it is available.
        var bookResult = bookRepository.findBookDataById(bookId);
        if (bookResult.isEmpty()) return false;

        var book = bookResult.get();

        if (Boolean.FALSE.equals(book.isAvailable())) return false;
        if (book.price() == null || book.price() < 0) return false;

        // Find the seller.
        if (book.sellerEmail() == null) return false;

        Optional<Student> seller =
                studentRepository.findByEmail(book.sellerEmail());

        if (seller.isEmpty()) return false;

        // Prevent students from purchasing their own books.
        if (buyer.get().getStudentId().equals(seller.get().getStudentId())) {
            return false;
        }

        // Create the transaction.
        Transaction transaction = new Transaction();

        String transactionId = UUID.randomUUID().toString();

        transaction.setTransactionId(transactionId);
        transaction.setBuyerId(buyer.get().getStudentId());
        transaction.setSellerId(seller.get().getStudentId());
        transaction.setBookId(bookId);
        transaction.setAmount(book.price());
        transaction.setPaymentStatus("Paid");
        transaction.setTransactionStatus(PENDING);
        transaction.setRefunded(false);

        // Save the transaction.
        try {
            transactionRepository.save(transaction);
        } catch (RuntimeException e) {
            return false;
        }

        // Mark the book unavailable so it cannot be purchased again.
        try {
            if (!bookRepository.markAsSoldIfAvailable(bookId)) {
                transactionRepository.deleteById(transactionId);
                return false;
            }
        } catch (RuntimeException e) {
            transactionRepository.deleteById(transactionId);
            return false;
        }

        return true;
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

    /** Refunds a purchase if the student has not yet acquired the book. */
    public boolean refundPendingTransaction(String transactionId, String email) {
        if (transactionId == null || email == null) return false;

        // Find the student requesting the refund.
        Optional<String> buyerId = findStudentId(email);
        if (buyerId.isEmpty()) return false;

        // Find the transaction.
        Optional<Transaction> found = transactionRepository.findById(transactionId);
        if (found.isEmpty()) return false;

        Transaction transaction = found.get();

        // Make sure this transaction belongs to the logged-in student.
        if (!buyerId.get().equals(transaction.getBuyerId())) return false;

        // Only allow refunds before the book has been picked up.
        if (!PENDING.equals(transaction.getTransactionStatus())) return false;

        // Prevent duplicate refunds.
        if (Boolean.TRUE.equals(transaction.getRefunded())) return false;

        // Process the simulated refund.
        boolean refundSuccessful =
                transactionRepository.refundPendingTransaction(
                        transactionId, buyerId.get());

        if (!refundSuccessful) return false;

        // Put the original book listing back on the marketplace.
        return bookRepository.markAsAvailable(transaction.getBookId());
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
