package com.egg.controller;

import com.egg.model.Dispute;
import com.egg.service.DisputeService;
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

    public boolean openDispute(Dispute dispute) {
        return disputeService.validateDispute(dispute);
    }

    @PostMapping
    public ResponseEntity<Boolean> openDisputeEndpoint(@RequestBody Dispute dispute) {
        boolean opened = openDispute(dispute);
        HttpStatus status = opened ? HttpStatus.CREATED : HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status).body(opened);
    }
}