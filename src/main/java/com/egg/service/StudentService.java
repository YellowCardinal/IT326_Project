package com.egg.service;

import com.egg.model.Student;
import com.egg.model.Transaction;
import com.egg.model.Meeting;
import com.egg.operations.StudentOperations;

import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Objects;
import java.util.List;

@Service
public class StudentService {
    private final StudentOperations studentOperations;
    private final MeetingService meetingService;

    public StudentService(
            StudentOperations studentOperations,
            MeetingService meetingService) {

        this.studentOperations = studentOperations;
        this.meetingService = meetingService;
    }

    public boolean validateCredentials(String email, String password) {
        if (email == null || password == null) return false;

        return studentOperations.findByEmail(email.trim().toLowerCase(Locale.ROOT))
                .filter(student -> Objects.equals(student.getPassword(), password))
                .filter(student -> !Boolean.TRUE.equals(student.getIsBanned()))
                .isPresent();
    }

    public Student findByEmail(String email) {
        if (email == null) return null;

        return studentOperations.findByEmail(email.trim().toLowerCase(Locale.ROOT))
                .orElse(null);
    }

    public RegistrationResult register(
            String emailInput,
            String firstName,
            String lastName,
            String password,
            String confirmPassword) {

        if (emailInput == null || firstName == null || lastName == null
                || password == null || confirmPassword == null) {
            return new RegistrationResult(400, "Enter your name, email, and both password fields");
        }

        String email = emailInput.trim().toLowerCase(Locale.ROOT);

        if (!email.matches("^[^@\\s]+@ilstu\\.edu$")) {
            return new RegistrationResult(400, "Use your @ilstu.edu school email");
        }

        if (password.isBlank()) {
            return new RegistrationResult(400, "Enter a password");
        }

        if (firstName.isBlank() || lastName.isBlank()) {
            return new RegistrationResult(400, "Enter your first and last name");
        }

        if (!password.equals(confirmPassword)) {
            return new RegistrationResult(400, "Passwords do not match");
        }

        Student existing = studentOperations.findByEmail(email).orElse(null);

        if (existing != null && Boolean.TRUE.equals(existing.getIsBanned())) {
            return new RegistrationResult(403, "Can't use that email");
        }

        if (existing != null) {
            return new RegistrationResult(409, "Account already exists with that email");
        }

        Student student = new Student();
        student.setEmail(email);
        student.setIsuEmail(email);
        student.setFirstName(firstName.trim());
        student.setLastName(lastName.trim());
        student.setPassword(password);
        student.setIsBanned(false);

        studentOperations.save(student);

        return new RegistrationResult(201, "Account Created");
    }

    public UpdateProfileResult updateProfile(
            String email, String firstName, String lastName) {

        if(firstName == null || lastName == null
                || firstName.isBlank() || lastName.isBlank()) {
            return new UpdateProfileResult(400, "Enter your first and last name");
        }

        Student student = findByEmail(email);

        if(student == null) {
            return new UpdateProfileResult(404, "Account not found");
        }

        if(Boolean.TRUE.equals(student.getIsBanned())) {
            return new UpdateProfileResult(403, "Account disabled");
        }

        student.setFirstName(firstName.trim());
        student.setLastName(lastName.trim());

        studentOperations.save(student);

        return new UpdateProfileResult(200, "Profile updated successfully");
    }

    public DeleteAccountResult deleteAccount(String email) {
        Student student = findByEmail(email);

        if(student == null) {
            return new DeleteAccountResult(404, "Account not found");
        }

        List<Transaction> transactions =
                studentOperations.findStudentTransactions(student.getStudentId());

        for(Transaction transaction : transactions) {

            Meeting meeting = studentOperations
                    .findMeetingByTransactionId(transaction.getTransactionId())
                    .orElse(null);

            if(meeting != null && !"CANCELLED".equals(meeting.getStatus())) {
                if(!meetingService.cancelMeeting(meeting.getMeetingId())) {
                    return new DeleteAccountResult(500, "Unable to cancel meeting");
                }
            }
        }

        studentOperations.deleteStudentBooks(student.getEmail());

        if(!studentOperations.deleteByEmail(student.getEmail())) {
            return new DeleteAccountResult(500, "Unable to delete account");
        }

        return new DeleteAccountResult(200, "Account deleted successfully");
    }

    public record DeleteAccountResult(int status, String message) { }
    public record RegistrationResult(int status, String message) { }
    public record UpdateProfileResult(int status, String message) { }
}