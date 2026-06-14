package com.payment.payment_service.controller;

import com.payment.payment_service.model.entity.FraudAlert;
import com.payment.payment_service.service.FraudDetectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/fraud")
public class FraudController {
    @Autowired private FraudDetectionService fraudDetectionService;

    @GetMapping("/alerts")
    public ResponseEntity<List<FraudAlert>> getOpenAlerts() {
        return ResponseEntity.ok(fraudDetectionService.getOpenAlerts());
    }

    @PutMapping("/alerts/{id}/resolve")
    public ResponseEntity<FraudAlert> resolveAlert(
            @PathVariable Long id, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(fraudDetectionService.resolveAlert(
            id,
            body.getOrDefault("resolvedBy", "system"),
            body.getOrDefault("note", "")));
    }
}