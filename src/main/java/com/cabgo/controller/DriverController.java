package com.cabgo.controller;

import com.cabgo.dto.response.DriverResponse;
import com.cabgo.dto.response.RideResponse;
import com.cabgo.enums.DriverStatus;
import com.cabgo.service.DriverService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/drivers")
public class DriverController {

    @Autowired
    private DriverService driverService;

    @GetMapping("/profile")
    public ResponseEntity<DriverResponse> getDriverProfile(Principal principal) {
        DriverResponse driverProfile = driverService.getDriverProfile(principal.getName());
        return ResponseEntity.ok(driverProfile);
    }

    @PutMapping("/status")
    public ResponseEntity<DriverResponse> updateStatus(Principal principal, @RequestParam DriverStatus status) {
        DriverResponse updatedDriver = driverService.updateStatus(principal.getName(), status);
        return ResponseEntity.ok(updatedDriver);
    }

    @PutMapping("/location")
    public ResponseEntity<DriverResponse> updateLocation(Principal principal, @RequestParam Double latitude, @RequestParam Double longitude) {
        DriverResponse updatedDriver = driverService.updateLocation(principal.getName(), latitude, longitude);
        return ResponseEntity.ok(updatedDriver);
    }

    @GetMapping("/rides")
    public ResponseEntity<List<RideResponse>> getAssignedRides(Principal principal) {
        List<RideResponse> assignedRides = driverService.getAssignedRides(principal.getName());
        return ResponseEntity.ok(assignedRides);
    }

    @GetMapping("/rating")
    public ResponseEntity<Double> getAverageRating(Principal principal) {
        Double rating = driverService.getAverageRating(principal.getName());
        return ResponseEntity.ok(rating);
    }
}
