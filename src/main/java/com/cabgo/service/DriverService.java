package com.cabgo.service;

import com.cabgo.dto.response.DriverResponse;
import com.cabgo.dto.response.RideResponse;
import com.cabgo.enums.DriverStatus;

import java.util.List;

public interface DriverService {
    DriverResponse getDriverProfile(String email);
    DriverResponse updateStatus(String email, DriverStatus status);
    DriverResponse updateLocation(String email, Double latitude, Double longitude);
    List<RideResponse> getAssignedRides(String email);
    Double getAverageRating(String email);
}
