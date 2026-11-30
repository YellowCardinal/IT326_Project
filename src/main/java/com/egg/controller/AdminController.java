package com.egg.controller;

import com.egg.service.AdminService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Locale;

@RestController
public class AdminController {
    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/api/admin/reported-books")
    public ResponseEntity<?> reportedBooks(HttpServletRequest request) {
        if (!isAdmin(request)) return unauthorized();
        return ResponseEntity.ok(adminService.getReportedBooks());
    }

    @GetMapping("/api/admin/disputes")
    public ResponseEntity<?> disputes(HttpServletRequest request) {
        if (!isAdmin(request)) return unauthorized();
        return ResponseEntity.ok(adminService.getDisputes());
    }

    @PostMapping("/api/admin/disputes/resolve")
    public ResponseEntity<MessageResponse> resolveDispute(
            @RequestBody ResolveDisputeRequest request, HttpServletRequest servletRequest) {
        if (!isAdmin(servletRequest)) return unauthorized();
        if (!adminService.resolveDispute(request.disputeId(), request.action())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new MessageResponse("Dispute could not be resolved"));
        }
        return ResponseEntity.ok(new MessageResponse("Dispute resolution saved"));
    }

    @PostMapping("/api/admin/login")
    public ResponseEntity<MessageResponse> adminLogin(
            @RequestBody LoginRequest login, HttpServletRequest request) {
        if (!adminService.validateCredentials(login.username(), login.password())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse("Invalid username or password"));
        }
        HttpSession session = request.getSession(true);
        session.setAttribute("loggedInAccountEmail", login.username().trim().toLowerCase(Locale.ROOT));
        session.setAttribute("loggedInAccountRole", "ADMIN");
        return ResponseEntity.ok(new MessageResponse("Admin login successful"));
    }

    @PostMapping("/api/admin/ban-student")
    public ResponseEntity<MessageResponse> banStudent(
            @RequestBody EmailRequest request, HttpServletRequest servletRequest) {
        if (!isAdmin(servletRequest)) return unauthorized();
        if (!adminService.validateBan(request.email())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new MessageResponse("Student email was not found"));
        }
        return ResponseEntity.ok(new MessageResponse("Student email banned"));
    }

    @PostMapping("/api/admin/delete-student")
    public ResponseEntity<MessageResponse> deleteStudent(
            @RequestBody StudentIdRequest request, HttpServletRequest servletRequest) {
        if (!isAdmin(servletRequest)) return unauthorized();
        if (!adminService.deleteStudentAccount(request.studentId())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new MessageResponse("Student account was not found"));
        }
        return ResponseEntity.ok(new MessageResponse("Student account deleted"));
    }

    @PostMapping("/api/admin/delete-student-by-email")
    public ResponseEntity<MessageResponse> deleteStudentByEmail(
            @RequestBody EmailRequest request, HttpServletRequest servletRequest) {
        if (!isAdmin(servletRequest)) return unauthorized();
        if (!adminService.deleteStudentAccountByEmail(request.email())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new MessageResponse("Student account was not found"));
        }
        return ResponseEntity.ok(new MessageResponse("Student account deleted"));
    }

    @PostMapping("/api/admin/reported-books/delete-book")
    public ResponseEntity<MessageResponse> deleteReportedBook(
            @RequestBody BookIdRequest request, HttpServletRequest servletRequest) {
        if (!isAdmin(servletRequest)) return unauthorized();
        if (!adminService.deleteReportedBook(request.bookId())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new MessageResponse("Book was not found"));
        }
        return ResponseEntity.ok(new MessageResponse("Book deleted"));
    }

    @PostMapping("/api/admin/reported-books/remove-report")
    public ResponseEntity<MessageResponse> removeReportedBook(
            @RequestBody ReportIdRequest request, HttpServletRequest servletRequest) {
        if (!isAdmin(servletRequest)) return unauthorized();
        if (!adminService.removeReportedBook(request.reportId())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new MessageResponse("Report was not found"));
        }
        return ResponseEntity.ok(new MessageResponse("Report removed from list"));
    }

    @PostMapping("/api/admin/reported-books/remove-student")
    public ResponseEntity<MessageResponse> removeStudentFromReport(
            @RequestBody SellerEmailRequest request, HttpServletRequest servletRequest) {
        if (!isAdmin(servletRequest)) return unauthorized();
        if (!adminService.removeStudentAndBook(request.sellerEmail(), request.bookId())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new MessageResponse("Seller or book was not found"));
        }
        return ResponseEntity.ok(new MessageResponse("Seller account banned and book deleted"));
    }

    private boolean isAdmin(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && "ADMIN".equals(session.getAttribute("loggedInAccountRole"));
    }

    private ResponseEntity<MessageResponse> unauthorized() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new MessageResponse("Admin login required"));
    }

    public record LoginRequest(String username, String password) { }
    public record EmailRequest(String email) { }
    public record StudentIdRequest(String studentId) { }
    public record BookIdRequest(String bookId) { }
    public record ReportIdRequest(String reportId) { }
    public record SellerEmailRequest(String sellerEmail, String bookId) { }
    public record ResolveDisputeRequest(String disputeId, String action) { }
    public record MessageResponse(String message) { }
}
