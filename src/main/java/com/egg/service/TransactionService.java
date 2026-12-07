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
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class TransactionService {
    private static final String PENDING = "Pending";
    private static final String COMPLETED = "Completed";
    private static final int MAX_LOCATION_LENGTH = 100;

    private final TransactionRepository transactionRepository;
    private final StudentRepository studentRepository;
    private final BookRepository bookRepository;
    private final MeetingService meetingService;

    public TransactionService(
            TransactionRepository transactionRepository, StudentRepository studentRepository,
            BookRepository bookRepository, MeetingService meetingService) {
        this.transactionRepository = transactionRepository;
        this.studentRepository = studentRepository;
        this.bookRepository = bookRepository;
        this.meetingService = meetingService;
    }

    /**
     * Simulates payment, records the purchase, and schedules the pickup meeting.
     * The transaction and the meeting are created together, so if any step fails
     * everything is undone and the book goes back on sale.
     */
    public boolean payForBook(
            String bookId, String buyerEmail, String location, Instant meetingTime) {

        if (bookId == null || bookId.isBlank()
                || buyerEmail == null || buyerEmail.isBlank()) {
            return false;
        }

        // Check the meeting details first, before anything is created.
        if (location == null || location.isBlank()
                || location.trim().length() > MAX_LOCATION_LENGTH
                || meetingTime == null) {
            return false;
        }
        String cleanLocation = location.trim();
        // Spring stores LocalDateTime using the server's time zone, so convert the same way here.
        LocalDateTime meetingDateTime =
                LocalDateTime.ofInstant(meetingTime, ZoneId.systemDefault());
        if (!meetingService.validateMeeting(
                new Meeting(null, null, cleanLocation, meetingDateTime, null))) {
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

        // Schedule the pickup meeting for this transaction.
        boolean scheduled;
        try {
            scheduled = meetingService.scheduleMeeting(
                    new Meeting(null, transactionId, cleanLocation, meetingDateTime, null));
        } catch (RuntimeException e) {
            scheduled = false;
        }

        if (!scheduled) {
            // Undo the purchase so the student isn't charged without a meeting.
            transactionRepository.deleteById(transactionId);
            bookRepository.markAsAvailable(bookId);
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

    // ---- Meeting changes: allowed for the buyer or the seller while the purchase is Pending ----

    /** Meeting details for the reschedule page, if this student is the buyer or seller. */
    public Optional<MeetingDetails> getMeetingDetails(String transactionId, String email) {
        return findParticipantTransaction(transactionId, email).map(t -> {
            Meeting meeting = transactionRepository
                    .findMeetingByTransactionId(t.getTransactionId())
                    .orElse(null);
            String title = transactionRepository.findBookTitle(t.getBookId())
                    .orElse("Unknown book");

            return new MeetingDetails(
                    t.getTransactionId(),
                    title,
                    meeting == null ? null : meeting.getLocation(),
                    meetingInstant(meeting),
                    meeting == null ? null : meeting.getStatus(),
                    t.getTransactionStatus());
        });
    }

    /** Changes the meeting's location and time. Also works on a cancelled meeting. */
    public boolean rescheduleMeeting(
            String transactionId, String email, String location, Instant meetingTime) {

        if (location == null || location.isBlank()
                || location.trim().length() > MAX_LOCATION_LENGTH
                || meetingTime == null) {
            return false;
        }

        Optional<Transaction> found = findParticipantTransaction(transactionId, email);
        if (found.isEmpty()) return false;
        if (!PENDING.equals(found.get().getTransactionStatus())) return false;

        Optional<Meeting> meeting =
                transactionRepository.findMeetingByTransactionId(found.get().getTransactionId());
        if (meeting.isEmpty()) return false;

        // Spring stores LocalDateTime using the server's time zone, so convert the same way here.
        LocalDateTime newTime = LocalDateTime.ofInstant(meetingTime, ZoneId.systemDefault());
        return meetingService.updateMeeting(
                meeting.get().getMeetingId(), location.trim(), newTime);
    }

    /** Cancels only the meeting. The purchase stays Pending and a new time can be picked later. */
    public boolean cancelMeeting(String transactionId, String email) {
        Optional<Transaction> found = findParticipantTransaction(transactionId, email);
        if (found.isEmpty()) return false;
        if (!PENDING.equals(found.get().getTransactionStatus())) return false;

        return transactionRepository.findMeetingByTransactionId(found.get().getTransactionId())
                .map(meeting -> meetingService.cancelMeeting(meeting.getMeetingId()))
                .orElse(false);
    }

    // The transaction, but only if this student is its buyer or its seller
    private Optional<Transaction> findParticipantTransaction(String transactionId, String email) {
        if (transactionId == null || email == null) return Optional.empty();

        Optional<String> studentId = findStudentId(email);
        if (studentId.isEmpty()) return Optional.empty();

        return transactionRepository.findById(transactionId)
                .filter(t -> studentId.get().equals(t.getBuyerId())
                        || studentId.get().equals(t.getSellerId()));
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

                    // The pickup meeting for the pending sale, if there is one
                    Meeting meeting = pending
                            .flatMap(p -> transactionRepository
                                    .findMeetingByTransactionId(p.getTransactionId()))
                            .orElse(null);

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
                            canCancel,
                            pending.map(Transaction::getTransactionId).orElse(null),
                            meeting == null ? null : meeting.getLocation(),
                            meetingInstant(meeting),
                            meeting == null ? null : meeting.getStatus()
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
            boolean cancelled = transactionRepository.cancelPendingTransaction(
                    pending.get().getTransactionId(), sellerId);

            // The pickup meeting no longer applies.
            if (cancelled) cancelMeetingFor(pending.get().getTransactionId());
            return cancelled;
        }

        // If there is no pending sale, only an available listing can be canceled.
        if (!Boolean.TRUE.equals(book.isAvailable())) return false;

        // Atomically make the listing unavailable.
        return bookRepository.markAsSoldIfAvailable(bookId);
    }

    /**
     * Data returned to the seller's My Listings page. The last four fields describe the
     * pending sale and its meeting, and are null when the book has no pending sale.
     */
    public record SellerListing(
            String bookId,
            String title,
            String author,
            Double price,
            String condition,
            String status,
            boolean canCancel,
            String transactionId,
            String meetingLocation,
            Instant meetingTime,
            String meetingStatus) { }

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

        // Refunds are unavailable once the scheduled pickup time has arrived.
        Optional<Meeting> scheduledMeeting = transactionRepository
                .findMeetingByTransactionId(transactionId);
        if (scheduledMeeting.isEmpty()
                || scheduledMeeting.get().getDateTime() == null
                || !LocalDateTime.now().isBefore(scheduledMeeting.get().getDateTime())) {
            return false;
        }

        // Process the simulated refund.
        boolean refundSuccessful =
                transactionRepository.refundPendingTransaction(
                        transactionId, buyerId.get());

        if (!refundSuccessful) return false;

        // The pickup meeting no longer applies.
        scheduledMeeting.ifPresent(meeting -> meetingService.cancelMeeting(meeting.getMeetingId()));

        // Put the original book listing back on the marketplace.
        return bookRepository.markAsAvailable(transaction.getBookId());
    }

    // Cancels the meeting for a transaction, if it has one
    private void cancelMeetingFor(String transactionId) {
        transactionRepository.findMeetingByTransactionId(transactionId)
                .ifPresent(meeting -> meetingService.cancelMeeting(meeting.getMeetingId()));
    }

    // The session only stores the email, but transactions store the buyer's id
    private Optional<String> findStudentId(String email) {
        return studentRepository.findByEmail(email).map(Student::getStudentId);
    }

    // Spring reads the stored UTC date as a LocalDateTime in the server's time zone,
    // so converting back with the same zone recovers the exact moment in time.
    private Instant meetingInstant(Meeting meeting) {
        if (meeting == null || meeting.getDateTime() == null) return null;
        return meeting.getDateTime().atZone(ZoneId.systemDefault()).toInstant();
    }

    private List<TransactionRow> rowsFor(String buyerId) {
        List<TransactionRow> rows = new ArrayList<>();
        for (Transaction t : transactionRepository.findByBuyerId(buyerId)) {
            String title = transactionRepository.findBookTitle(t.getBookId())
                    .orElse("Unknown book");
            Meeting meeting = transactionRepository
                    .findMeetingByTransactionId(t.getTransactionId())
                    .orElse(null);

            rows.add(new TransactionRow(
                    t.getTransactionId(),
                    title,
                    t.getAmount() == null ? 0.0 : t.getAmount(),
                    meeting == null ? null : meeting.getLocation(),
                    meetingInstant(meeting),
                    meeting == null ? null : meeting.getStatus(),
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
            String meetingStatus,
            String paymentStatus,
            String transactionStatus) { }

    // Sent to reschedule-meeting.html. Meeting fields are null if the transaction has no meeting.
    public record MeetingDetails(
            String transactionId,
            String bookTitle,
            String meetingLocation,
            Instant meetingTime,
            String meetingStatus,
            String transactionStatus) { }
}
