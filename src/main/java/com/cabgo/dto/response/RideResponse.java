package com.cabgo.dto.response;

import com.cabgo.enums.RideStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RideResponse {
    private Long id;
    private UserResponse passenger;
    private DriverResponse driver;
    private Double sourceLatitude;
    private Double sourceLongitude;
    private Double destinationLatitude;
    private Double destinationLongitude;
    private String sourceAddress;
    private String destinationAddress;
    private Double distanceKm;
    private Double fare;
    private RideStatus status;
    private PaymentResponse payment;
    private ReviewResponse review;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
