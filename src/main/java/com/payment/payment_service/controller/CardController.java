package com.payment.payment_service.controller;

import com.payment.payment_service.model.dto.CardRequest;
import com.payment.payment_service.model.entity.Card;
import com.payment.payment_service.service.CardService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cards")
public class CardController {
    @Autowired private CardService cardService;

    @PostMapping("/issue")
    public ResponseEntity<Card> issueCard(@Valid @RequestBody CardRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cardService.issueCard(request));
    }

    @PutMapping("/{id}/activate")
    public ResponseEntity<Card> activateCard(@PathVariable Long id) {
        return ResponseEntity.ok(cardService.activateCard(id));
    }

    @PutMapping("/{id}/block")
    public ResponseEntity<Card> blockCard(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(cardService.blockCard(id, body.getOrDefault("reason", "Requested by user")));
    }

    @PutMapping("/{id}/limit")
    public ResponseEntity<Card> updateLimit(@PathVariable Long id, @RequestBody Map<String, BigDecimal> body) {
        return ResponseEntity.ok(cardService.updateLimit(id, body.get("creditLimit")));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Card> getCard(@PathVariable Long id) {
        return ResponseEntity.ok(cardService.getCardById(id));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Card>> getCardsByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(cardService.getCardsByUserId(userId));
    }
}