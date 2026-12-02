package com.egg.controller;

import com.egg.model.Admin;
import com.egg.model.Student;
import com.egg.repository.AdminRepository;
import com.egg.repository.StudentRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AccountSessionController {
    private final StudentRepository studentRepository;
    private final AdminRepository adminRepository;

    public AccountSessionController(
            StudentRepository studentRepository, AdminRepository adminRepository) {
        this.studentRepository = studentRepository;
        this.adminRepository = adminRepository;
    }

    @GetMapping("/api/me")
    public ResponseEntity<?> currentAccount(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return notLoggedIn();

        Object emailValue = session.getAttribute("loggedInAccountEmail");
        Object roleValue = session.getAttribute("loggedInAccountRole");
        if (!(emailValue instanceof String email) || !(roleValue instanceof String role)) {
            return notLoggedIn();
        }
        if ("STUDENT".equals(role)) {
            return studentRepository.findByEmail(email)
                    .<ResponseEntity<?>>map(student -> ResponseEntity.ok(new AccountProfile(
                            "STUDENT", student.getFirstName(), student.getLastName(), student.getEmail())))
                    .orElseGet(() -> expire(session));
        }
        if ("ADMIN".equals(role)) {
            return adminRepository.findByEmail(email)
                    .<ResponseEntity<?>>map(admin -> ResponseEntity.ok(new AccountProfile(
                            "ADMIN", admin.getFirstName(), admin.getLastName(), admin.getEmail())))
                    .orElseGet(() -> expire(session));
        }
        return expire(session);
    }

    @PostMapping("/api/logout")
    public MessageResponse logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
        return new MessageResponse("Logged out");
    }

    private ResponseEntity<MessageResponse> notLoggedIn() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new MessageResponse("Not logged in"));
    }

    private ResponseEntity<MessageResponse> expire(HttpSession session) {
        session.invalidate();
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new MessageResponse("Account not found"));
    }

    public record AccountProfile(String role, String firstName, String lastName, String email) { }
    public record MessageResponse(String message) { }
}
