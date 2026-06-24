package com.cabgo.service;

import com.cabgo.dto.request.RideRequest;
import com.cabgo.dto.response.RideResponse;

import java.util.List;

public interface RideService {
    RideResponse createRideRequest(String passengerEmail, RideRequest rideRequest);
    RideResponse matchAndAssignDriver(Long rideId);
    RideResponse acceptRide(String driverEmail, Long rideId);
    RideResponse rejectRide(String driverEmail, Long rideId);
    RideResponse startRide(String driverEmail, Long rideId);
    RideResponse completeRide(String driverEmail, Long rideId);
    RideResponse cancelRide(Long rideId, String userEmail);
    RideResponse trackRideStatus(Long rideId);
    List<RideResponse> getAllRides();
}
