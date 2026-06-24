package com.cabgo.mapper;

import com.cabgo.entity.*;
import com.cabgo.dto.response.*;

import java.util.Collections;
import java.util.stream.Collectors;

public class DtoMapper {

    public static UserResponse toUserResponse(User user) {
        if (user == null) {
            return null;
        }
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .roles(user.getRoles() != null ? 
                        user.getRoles().stream()
                                .map(role -> role.getName().name())
                                .collect(Collectors.toList()) : Collections.emptyList())
                .build();
    }

    public static VehicleResponse toVehicleResponse(Vehicle vehicle) {
        if (vehicle == null) {
            return null;
        }
        return VehicleResponse.builder()
                .id(vehicle.getId())
                .licensePlate(vehicle.getLicensePlate())
                .model(vehicle.getModel())
                .color(vehicle.getColor())
                .type(vehicle.getType())
                .build();
    }

    public static DriverResponse toDriverResponse(Driver driver) {
        if (driver == null) {
            return null;
        }
        return DriverResponse.builder()
                .id(driver.getId())
                .user(toUserResponse(driver.getUser()))
                .licenseNumber(driver.getLicenseNumber())
                .rating(driver.getRating())
                .status(driver.getStatus())
                .latitude(driver.getLatitude())
                .longitude(driver.getLongitude())
                .vehicle(toVehicleResponse(driver.getVehicle()))
                .build();
    }

    public static PaymentResponse toPaymentResponse(Payment payment) {
        if (payment == null) {
            return null;
        }
        return PaymentResponse.builder()
                .id(payment.getId())
                .rideId(payment.getRide() != null ? payment.getRide().getId() : null)
                .amount(payment.getAmount())
                .status(payment.getStatus())
                .transactionId(payment.getTransactionId())
                .paymentMethod(payment.getPaymentMethod())
                .createdAt(payment.getCreatedAt())
                .build();
    }

    public static ReviewResponse toReviewResponse(Review review) {
        if (review == null) {
            return null;
        }
        return ReviewResponse.builder()
                .id(review.getId())
                .rideId(review.getRide() != null ? review.getRide().getId() : null)
                .rating(review.getRating())
                .comment(review.getComment())
                .createdAt(review.getCreatedAt())
                .build();
    }

    public static RideResponse toRideResponse(Ride ride) {
        if (ride == null) {
            return null;
        }
        return RideResponse.builder()
                .id(ride.getId())
                .passenger(toUserResponse(ride.getPassenger()))
                .driver(toDriverResponse(ride.getDriver()))
                .sourceLatitude(ride.getSourceLatitude())
                .sourceLongitude(ride.getSourceLongitude())
                .destinationLatitude(ride.getDestinationLatitude())
                .destinationLongitude(ride.getDestinationLongitude())
                .sourceAddress(ride.getSourceAddress())
                .destinationAddress(ride.getDestinationAddress())
                .distanceKm(ride.getDistanceKm())
                .fare(ride.getFare())
                .status(ride.getStatus())
                .payment(toPaymentResponse(ride.getPayment()))
                .review(toReviewResponse(ride.getReview()))
                .createdAt(ride.getCreatedAt())
                .updatedAt(ride.getUpdatedAt())
                .build();
    }
}
