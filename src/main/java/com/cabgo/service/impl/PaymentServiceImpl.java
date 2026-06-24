package com.cabgo.service.impl;

import com.cabgo.dto.request.PaymentSimulateRequest;
import com.cabgo.dto.response.PaymentResponse;
import com.cabgo.entity.Driver;
import com.cabgo.entity.Payment;
import com.cabgo.entity.User;
import com.cabgo.enums.PaymentStatus;
import com.cabgo.exception.BadRequestException;
import com.cabgo.exception.ResourceNotFoundException;
import com.cabgo.mapper.DtoMapper;
import com.cabgo.repository.DriverRepository;
import com.cabgo.repository.PaymentRepository;
import com.cabgo.repository.UserRepository;
import com.cabgo.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PaymentServiceImpl implements PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DriverRepository driverRepository;

    @Override
    @Transactional
    public PaymentResponse processPayment(Long paymentId, PaymentSimulateRequest simulateRequest) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment record not found with id: " + paymentId));

        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new BadRequestException("Payment is already processed (status: " + payment.getStatus() + ")");
        }

        // Simulate successful payment processing
        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setPaymentMethod(simulateRequest.getPaymentMethod());
        payment.setTransactionId(UUID.randomUUID().toString());

        Payment updatedPayment = paymentRepository.save(payment);
        return DtoMapper.toPaymentResponse(updatedPayment);
    }

    @Override
    public PaymentResponse getPaymentDetails(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment record not found with id: " + paymentId));
        return DtoMapper.toPaymentResponse(payment);
    }

    @Override
    public List<PaymentResponse> getPassengerPaymentHistory(String email) {
        User passenger = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));

        List<Payment> payments = paymentRepository.findByRidePassengerId(passenger.getId());
        return payments.stream()
                .map(DtoMapper::toPaymentResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<PaymentResponse> getDriverPaymentHistory(String email) {
        Driver driver = driverRepository.findByUserEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with email: " + email));

        List<Payment> payments = paymentRepository.findByRideDriverId(driver.getId());
        return payments.stream()
                .map(DtoMapper::toPaymentResponse)
                .collect(Collectors.toList());
    }
}
