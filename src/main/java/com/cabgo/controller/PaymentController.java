package com.cabgo.controller;

import com.cabgo.dto.request.PaymentSimulateRequest;
import com.cabgo.dto.response.PaymentResponse;
import com.cabgo.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/{id}/simulate")
    public ResponseEntity<PaymentResponse> processPayment(
            @PathVariable Long id,
            @Valid @RequestBody PaymentSimulateRequest simulateRequest) {
        PaymentResponse response = paymentService.processPayment(id, simulateRequest);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getPaymentDetails(@PathVariable Long id) {
        PaymentResponse response = paymentService.getPaymentDetails(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/passenger")
    public ResponseEntity<List<PaymentResponse>> getPassengerPaymentHistory(Principal principal) {
        List<PaymentResponse> response = paymentService.getPassengerPaymentHistory(principal.getName());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/driver")
    public ResponseEntity<List<PaymentResponse>> getDriverPaymentHistory(Principal principal) {
        List<PaymentResponse> response = paymentService.getDriverPaymentHistory(principal.getName());
        return ResponseEntity.ok(response);
    }
}
