package com.egg.controller;

import com.egg.model.Student;
import com.egg.service.StudentService;

import jakarta.mail.Message;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.apache.catalina.connector.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;

import java.util.Objects;

@RestController
public class StudentController {
    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping("/api/student/register")
    public ResponseEntity<MessageResponse> register(@RequestBody RegistrationRequest request) {
        StudentService.RegistrationResult result = studentService.register(
                request.email(), request.firstName(), request.lastName(),
                request.password(), request.confirmPassword());

        return ResponseEntity.status(result.status())
                .body(new MessageResponse(result.message()));
    }

    @PostMapping("/api/student/login")
    public ResponseEntity<MessageResponse> studentLogin(
            @RequestBody LoginRequest login, HttpServletRequest request) {

        Student student = studentService.findByEmail(login.username());

        if (student != null
                && Objects.equals(student.getPassword(), login.password())
                && Boolean.TRUE.equals(student.getIsBanned())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse("Account disabled"));
        }

        if (!studentService.validateCredentials(login.username(), login.password())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse("Invalid username or password"));
        }

        String email = login.username().trim().toLowerCase(java.util.Locale.ROOT);

        HttpSession session = request.getSession(true);
        session.setAttribute("loggedInAccountEmail", email);
        session.setAttribute("loggedInAccountRole", "STUDENT");

        return ResponseEntity.ok(new MessageResponse("Student login successful"));
    }

    @GetMapping("/api/student/profile")
    public ResponseEntity<?> retrieveProfile(HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        if(session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse("Not logged in"));
        }

        String email = (String) session.getAttribute("loggedInAccountEmail");
        String role = (String) session.getAttribute("loggedInAccountRole");

        if(email == null || !"STUDENT".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new MessageResponse("Access denied"));
        }

        Student student = studentService.findByEmail(email);

        if(student == null) {
            session.invalidate();

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse("Account not found"));
        }

        return ResponseEntity.ok(new AccountProfile(
                "STUDENT",
                student.getFirstName(),
                student.getLastName(),
                student.getEmail()));
    }

    @PutMapping("/api/student/profile")
    public ResponseEntity<MessageResponse> updateProfile(
            @RequestBody UpdateProfileRequest profile,
            HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        if(session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse("Not logged in"));
        }

        String email = (String) session.getAttribute("loggedInAccountEmail");
        String role = (String) session.getAttribute("loggedInAccountRole");

        if(email == null || !"STUDENT".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new MessageResponse("Access denied"));
        }

        StudentService.UpdateProfileResult result =
                studentService.updateProfile(
                        email, profile.firstName(), profile.lastName());

        return ResponseEntity.status(result.status())
                .body(new MessageResponse(result.message()));
    }

    @DeleteMapping("/api/student/profile")
    public ResponseEntity<MessageResponse> deleteAccount(HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        if(session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse("Not logged in"));
        }

        String email = (String) session.getAttribute("loggedInAccountEmail");
        String role = (String) session.getAttribute("loggedInAccountRole");

        if(email == null || !"STUDENT".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new MessageResponse("Access denied"));
        }

        StudentService.DeleteAccountResult result =
                studentService.deleteAccount(email);

        if(result.status() == 200) {
            session.invalidate();
        }

        return ResponseEntity.status(result.status())
                .body(new MessageResponse(result.message()));
    }

    public record LoginRequest(String username, String password) { }

    public record RegistrationRequest(
            String email, String firstName, String lastName,
            String password, String confirmPassword) { }

    public record MessageResponse(String message) { }

    public record UpdateProfileRequest(String firstName, String lastName) { }

    public record AccountProfile(
            String role, String firstName, String lastName, String email) { }
}