package com.egg.operations;

import com.egg.model.Admin;
import com.egg.model.ReportedBook;
import com.egg.model.Dispute;
import com.egg.repository.BookRepository;
import com.egg.repository.AdminRepository;
import com.egg.repository.ReportedBookRepository;
import com.egg.repository.StudentRepository;
import com.egg.repository.TransactionRepository;
import com.egg.repository.DisputeRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.List;

/** Admin and student-account operations backed by the corresponding repositories. */
@Component
public class AdminOperations {
    private final AdminRepository adminRepository;
    private final StudentRepository studentRepository;
    private final BookRepository bookRepository;
    private final ReportedBookRepository reportedBookRepository;
    private final DisputeRepository disputeRepository;
    private final TransactionRepository transactionRepository;

    public AdminOperations(
            AdminRepository adminRepository,
            StudentRepository studentRepository,
            BookRepository bookRepository,
            ReportedBookRepository reportedBookRepository,
            DisputeRepository disputeRepository,
            TransactionRepository transactionRepository) {
        this.adminRepository = adminRepository;
        this.studentRepository = studentRepository;
        this.bookRepository = bookRepository;
        this.reportedBookRepository = reportedBookRepository;
        this.disputeRepository = disputeRepository;
        this.transactionRepository = transactionRepository;
    }

    public Optional<Admin> findAdminByEmail(String email) {
        return adminRepository.findByEmail(email);
    }

    public boolean banStudentEmail(String email) {
        if (studentRepository.findByEmail(email).isEmpty()) return false;
        studentRepository.setBannedByEmail(email, true);
        return true;
    }

    public boolean deleteStudentAccount(String studentId) {
        return studentRepository.deleteById(studentId) > 0;
    }

    public boolean deleteStudentAccountByEmail(String email) {
        return email != null && studentRepository.deleteByEmail(email) > 0;
    }

    public List<ReportedBookInfo> getReportedBooks() {
        return reportedBookRepository.findAll().stream()
                .map(report -> {
                    var book = bookRepository.findReportDetailsById(report.getBookId()).orElse(null);
                    return new ReportedBookInfo(
                            report.getReportId(), report.getBookId(), report.getReason(),
                            book == null ? "Book not found" : book.title(),
                            book == null ? null : book.isbn(),
                            book == null ? null : book.author(),
                            book == null ? null : book.price(),
                            book == null ? null : book.condition(),
                            book == null || book.sellerEmail() == null ? "" : book.sellerEmail());
                })
                .toList();
    }

    public boolean deleteReportedBook(String bookId) {
        if (bookRepository.findReportDetailsById(bookId).isEmpty()) return false;
        bookRepository.deleteById(bookId);
        return true;
    }

    public boolean removeReportedBook(String reportId) {
        return reportedBookRepository.deleteById(reportId);
    }

    public boolean removeStudentAndBook(String email, String bookId) {
        if (email == null || email.isBlank() || bookId == null || bookId.isBlank()
                || studentRepository.findByEmail(email).isEmpty()
                || bookRepository.findReportDetailsById(bookId).isEmpty()) return false;
        studentRepository.setBannedByEmail(email, true);
        bookRepository.deleteById(bookId);
        return true;
    }

    public List<DisputeInfo> getDisputes() {
        return disputeRepository.findAll().stream()
                .map(dispute -> {
                    String transactionId = dispute.getTransactionId();
                    var transaction = transactionId == null ? null
                            : transactionRepository.findById(transactionId).orElse(null);
                    String buyerId = transaction == null ? null : transaction.getBuyerId();
                    String buyerEmail = buyerId == null ? "" : studentRepository.findById(buyerId)
                            .map(student -> student.getEmail()).orElse("");
                    String sellerId = transaction == null ? null : transaction.getSellerId();
                    String sellerEmail = sellerId == null ? "" : studentRepository.findById(sellerId)
                            .map(student -> student.getEmail()).orElse("");
                    return new DisputeInfo(
                            dispute.getDisputeId(),
                            buyerId == null ? "" : buyerId,
                            buyerEmail,
                            sellerId == null ? "" : sellerId,
                            sellerEmail,
                            transaction == null ? "" : transaction.getBookId(),
                            transaction == null ? null : transaction.getTransactionStatus(),
                            dispute.getReason(), dispute.getDescription(),
                            dispute.getStatus(), dispute.getResolution());
                })
                .toList();
    }

    public boolean resolveDispute(String disputeId, String action) {
        if (disputeId == null || disputeId.isBlank()) return false;
        Dispute dispute = disputeRepository.findById(disputeId).orElse(null);
        if (dispute == null) return false;
        if (dispute.getResolution() != null && !dispute.getResolution().isBlank()) return false;

        String transactionId = dispute.getTransactionId();
        var transaction = transactionId == null ? null
                : transactionRepository.findById(transactionId).orElse(null);
        String buyerId = transaction == null ? null : transaction.getBuyerId();
        String buyerEmail = buyerId == null ? "" : studentRepository.findById(buyerId)
                .map(student -> student.getEmail()).orElse("");
        String transactionStatus;
        if ("REFUND".equals(action)) {
            dispute.setResolution(buyerEmail.isBlank()
                    ? "Refund selected; buyer email unavailable"
                    : "Refund selected for buyer " + buyerEmail);
            transactionStatus = "Refunded";
        } else if ("NO_REFUND".equals(action)) {
            dispute.setResolution("Resolved without refund");
            transactionStatus = "Resolved";
        } else {
            return false;
        }
        if (transaction == null) return false;
        dispute.setStatus("RESOLVED");
        disputeRepository.save(dispute);
        return transactionRepository.updateTransactionStatus(transactionId, transactionStatus);
    }

    public record ReportedBookInfo(
            String reportId, String bookId, String reason,
            String title, String isbn, String author, Double price,
            String condition, String sellerEmail) { }

    public record DisputeInfo(
            String disputeId, String buyerId, String buyerEmail,
            String sellerId, String sellerEmail,
            String bookId, String transactionStatus, String reason,
            String description, String status, String resolution) { }
}
