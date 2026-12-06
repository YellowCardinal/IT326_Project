package com.egg.controller;

import com.egg.service.TransactionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
public class TransactionController {
    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    // Processes a simulated payment for a book and schedules the pickup meeting.
    @PostMapping("/api/books/{bookId}/pay")
    public ResponseEntity<MessageResponse> payForBook(
            @PathVariable String bookId,
            @RequestBody PayRequest payRequest,
            HttpServletRequest request) {

        String email = loggedInStudentEmail(request);

        if (email == null) return unauthorized();

        if (!transactionService.payForBook(
                bookId, email, payRequest.location(), payRequest.meetingTime())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new MessageResponse(
                            "Payment could not be completed. Check the meeting details; "
                                    + "the book may also no longer be available."));
        }

        return ResponseEntity.ok(
                new MessageResponse("Payment successful!"));
    }

    // Fills the table on view-transaction.html with the logged-in student's purchases
    @GetMapping("/api/transactions")
    public ResponseEntity<?> myTransactions(HttpServletRequest request) {
        String email = loggedInStudentEmail(request);
        if (email == null) return unauthorized();
        return ResponseEntity.ok(transactionService.getTransactionsForBuyer(email));
    }

    // Displays all listings belonging to the logged-in seller.
    @GetMapping("/api/seller/listings")
    public ResponseEntity<?> sellerListings(HttpServletRequest request) {
        String email = loggedInStudentEmail(request);

        if (email == null) return unauthorized();

        return ResponseEntity.ok(
                transactionService.getSellerListings(email));
    }

    // Cancels a seller's listing or pending sale.
    @PostMapping("/api/seller/listings/{bookId}/cancel")
    public ResponseEntity<MessageResponse> cancelSale(
            @PathVariable String bookId,
            HttpServletRequest request) {

        String email = loggedInStudentEmail(request);

        if (email == null) return unauthorized();

        if (!transactionService.cancelSale(bookId, email)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new MessageResponse(
                            "Cancellation failed. The listing may already be completed or unavailable."));
        }

        return ResponseEntity.ok(
                new MessageResponse(
                        "Listing canceled successfully."));
    }

    // The "Confirm pickup" button on each row
    @PostMapping("/api/transactions/{id}/confirm-pickup")
    public ResponseEntity<MessageResponse> confirmPickup(
            @PathVariable String id, HttpServletRequest request) {
        String email = loggedInStudentEmail(request);
        if (email == null) return unauthorized();

        // The service must check that this student is the buyer of transaction {id}
        if (!transactionService.confirmPickup(id, email)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new MessageResponse("Pickup could not be confirmed"));
        }
        return ResponseEntity.ok(new MessageResponse("Pickup confirmed"));
    }

    // Processes a simulated refund for a book that has not been picked up.
    @PostMapping("/api/transactions/{id}/refund")
    public ResponseEntity<MessageResponse> refundTransaction(
            @PathVariable String id, HttpServletRequest request) {

        String email = loggedInStudentEmail(request);

        if (email == null) return unauthorized();

        if (!transactionService.refundPendingTransaction(id, email)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new MessageResponse(
                            "Refund could not be processed. The transaction may no longer be eligible."));
        }

        return ResponseEntity.ok(
                new MessageResponse("Refund successful!"));
    }

    // Returns the student's email, or null if nobody (or a non-student) is logged in
    private String loggedInStudentEmail(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || !"STUDENT".equals(session.getAttribute("loggedInAccountRole"))) {
            return null;
        }
        return (String) session.getAttribute("loggedInAccountEmail");
    }

    private ResponseEntity<MessageResponse> unauthorized() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new MessageResponse("Student login required"));
    }

    // Sent by schedule-meeting.html. meetingTime is an exact UTC moment, e.g. "2026-12-07T20:00:00.000Z"
    public record PayRequest(String location, Instant meetingTime) { }

    public record MessageResponse(String message) { }
}
