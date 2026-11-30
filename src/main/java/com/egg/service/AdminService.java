package com.egg.service;

import com.egg.operations.AdminOperations;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Objects;
import java.util.List;

@Service
public class AdminService {
    private final AdminOperations adminOperations;

    public AdminService(AdminOperations adminOperations) {
        this.adminOperations = adminOperations;
    }

    public boolean validateCredentials(String email, String password) {
        if (email == null || password == null) return false;
        return adminOperations.findAdminByEmail(email.trim().toLowerCase(Locale.ROOT))
                .filter(admin -> Objects.equals(admin.getPassword(), password))
                .isPresent();
    }

    public boolean validateBan(String email) {
        if (email == null || !email.trim().toLowerCase(Locale.ROOT)
                .matches("^[^@\\s]+@ilstu\\.edu$")) return false;
        return adminOperations.banStudentEmail(email.trim().toLowerCase(Locale.ROOT));
    }

    public boolean deleteStudentAccount(String studentId) {
        return studentId != null && adminOperations.deleteStudentAccount(studentId);
    }

    public boolean deleteStudentAccountByEmail(String email) {
        return email != null && adminOperations.deleteStudentAccountByEmail(
                email.trim().toLowerCase(Locale.ROOT));
    }

    public List<AdminOperations.ReportedBookInfo> getReportedBooks() {
        return adminOperations.getReportedBooks();
    }

    public boolean deleteReportedBook(String bookId) {
        return bookId != null && adminOperations.deleteReportedBook(bookId);
    }

    public boolean removeReportedBook(String reportId) {
        return reportId != null && adminOperations.removeReportedBook(reportId);
    }

    public boolean removeStudentAndBook(String email, String bookId) {
        return adminOperations.removeStudentAndBook(email, bookId);
    }

    public List<AdminOperations.DisputeInfo> getDisputes() {
        return adminOperations.getDisputes();
    }

    public boolean resolveDispute(String disputeId, String action) {
        return adminOperations.resolveDispute(disputeId, action);
    }
}
