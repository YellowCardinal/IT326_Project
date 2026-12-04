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

    /** Returns all book listings belonging to the logged-in seller. */
    public List<SellerListing> getSellerListings(String email) {
        if (email == null || email.isBlank()) return List.of();

        Optional<Student> seller = studentRepository.findByEmail(email);
        if (seller.isEmpty()) return List.of();

        String sellerId = seller.get().getStudentId();

        return bookRepository.findBySellerEmail(email).stream()
                .map(book -> {
                    Optional<Transaction> pending =
                            transactionRepository.findPendingByBookIdAndSellerId(
                                    book.id(), sellerId);

                    String status;
                    boolean canCancel;

                    if (pending.isPresent()) {
                        status = "Pending pickup";
                        canCancel = true;
                    } else if (Boolean.TRUE.equals(book.isAvailable())) {
                        status = "Available";
                        canCancel = true;
                    } else {
                        status = "Unavailable";
                        canCancel = false;
                    }

                    return new SellerListing(
                            book.id(),
                            book.title(),
                            book.author(),
                            book.price(),
                            book.condition(),
                            status,
                            canCancel
                    );
                })
                .toList();
    }

    /** Cancels a seller's listing, including a paid sale awaiting pickup. */
    public boolean cancelSale(String bookId, String email) {
        if (bookId == null || bookId.isBlank()
                || email == null || email.isBlank()) {
            return false;
        }

        Optional<Student> seller = studentRepository.findByEmail(email);
        if (seller.isEmpty()) return false;

        String sellerId = seller.get().getStudentId();

        // Verify the book exists and belongs to this seller.
        Optional<BookRepository.BookData> found =
                bookRepository.findBookDataById(bookId);

        if (found.isEmpty()) return false;

        BookRepository.BookData book = found.get();

        if (book.sellerEmail() == null
                || !book.sellerEmail().equalsIgnoreCase(email)) {
            return false;
        }

        // Check whether someone has paid but not confirmed pickup.
        Optional<Transaction> pending =
                transactionRepository.findPendingByBookIdAndSellerId(
                        bookId, sellerId);

        if (pending.isPresent()) {
            // Keep the book unavailable.
            if (!bookRepository.markUnavailable(bookId)) return false;

            // Cancel the pending sale and simulate the buyer's refund.
            return transactionRepository.cancelPendingTransaction(
                    pending.get().getTransactionId(), sellerId);
        }

        // If there is no pending sale, only an available listing can be canceled.
        if (!Boolean.TRUE.equals(book.isAvailable())) return false;

        // Atomically make the listing unavailable.
        return bookRepository.markAsSoldIfAvailable(bookId);
    }

    /** Data returned to the seller's My Listings page. */
    public record SellerListing(
            String bookId,
            String title,
            String author,
            Double price,
            String condition,
            String status,
            boolean canCancel) { 
                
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
