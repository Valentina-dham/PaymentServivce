package com.payment.payment_service.controller;

import com.payment.payment_service.model.dto.PaymentRequest;
import com.payment.payment_service.model.dto.RefundRequest;
import com.payment.payment_service.model.entity.Refund;
import com.payment.payment_service.model.entity.Transaction;
import com.payment.payment_service.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payments", description = "Initiate payments and refunds")
public class PaymentController {

    @Autowired private PaymentService paymentService;

    @Operation(summary = "Initiate a payment",
               description = "Process a card payment through fraud detection and network simulation")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Payment processed"),
        @ApiResponse(responseCode = "400", description = "Invalid card or CVV"),
        @ApiResponse(responseCode = "403", description = "Fraud detected"),
        @ApiResponse(responseCode = "404", description = "Card not found"),
        @ApiResponse(responseCode = "422", description = "Insufficient funds")
    })
    @PostMapping("/initiate")
    public ResponseEntity<Transaction> initiatePayment(@Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.initiatePayment(request));
    }

    @Operation(summary = "Initiate a refund",
               description = "Refund a previously approved transaction. Partial refunds supported.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Refund processed"),
        @ApiResponse(responseCode = "404", description = "Transaction not found"),
        @ApiResponse(responseCode = "422", description = "Transaction not eligible for refund")
    })
    @PostMapping("/refund")
    public ResponseEntity<Refund> initiateRefund(@Valid @RequestBody RefundRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.initiateRefund(request));
    }

    @Operation(summary = "Get transaction by ID")
    @ApiResponse(responseCode = "404", description = "Transaction not found")
    @GetMapping("/{transactionId}")
    public ResponseEntity<Transaction> getTransaction(
            @Parameter(description = "Transaction ID e.g. TXN-ABC123456789")
            @PathVariable String transactionId) {
        return ResponseEntity.ok(paymentService.getTransaction(transactionId));
    }

    @Operation(summary = "Get transaction history for a card")
    @GetMapping("/history/{cardId}")
    public ResponseEntity<List<Transaction>> getHistory(
            @Parameter(description = "Card database ID")
            @PathVariable Long cardId) {
        return ResponseEntity.ok(paymentService.getTransactionHistory(cardId));
    }
}