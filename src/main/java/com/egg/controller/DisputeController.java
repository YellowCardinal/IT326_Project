package com.egg.controller;

import com.egg.service.DisputeService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/disputes")
public class DisputeController {

    private final DisputeService disputeService;

    public DisputeController(DisputeService disputeService) {
        this.disputeService = disputeService;
    }

    @PostMapping
    public ResponseEntity<MessageResponse> openDisputeEndpoint(
            @RequestBody OpenDisputeRequest dispute, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse("Student login required."));
        }

        Object emailValue = session.getAttribute("loggedInAccountEmail");
        Object roleValue = session.getAttribute("loggedInAccountRole");
        if (!(emailValue instanceof String email) || !"STUDENT".equals(roleValue)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new MessageResponse("Only a logged-in student can open a dispute."));
        }

        if (dispute == null) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Dispute details are required."));
        }

        DisputeService.OpenDisputeResult result = disputeService.openDispute(
                dispute.transactionId(), email, dispute.reason(), dispute.description());
        return ResponseEntity.status(result.status())
                .body(new MessageResponse(result.message()));
    }

    public record OpenDisputeRequest(String transactionId, String reason, String description) { }
    public record MessageResponse(String message) { }
}
