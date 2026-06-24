package com.cabgo.service;

import com.cabgo.dto.request.PaymentSimulateRequest;
import com.cabgo.dto.response.PaymentResponse;

import java.util.List;

public interface PaymentService {
    PaymentResponse processPayment(Long paymentId, PaymentSimulateRequest simulateRequest);
    PaymentResponse getPaymentDetails(Long paymentId);
    List<PaymentResponse> getPassengerPaymentHistory(String email);
    List<PaymentResponse> getDriverPaymentHistory(String email);
}
