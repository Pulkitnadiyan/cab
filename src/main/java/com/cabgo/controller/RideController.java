package com.cabgo.controller;

import com.cabgo.dto.request.RideRequest;
import com.cabgo.dto.response.RideResponse;
import com.cabgo.service.RideService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/rides")
public class RideController {

    @Autowired
    private RideService rideService;

    @PostMapping
    public ResponseEntity<RideResponse> createRideRequest(Principal principal, @Valid @RequestBody RideRequest rideRequest) {
        RideResponse response = rideService.createRideRequest(principal.getName(), rideRequest);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/{id}/match")
    public ResponseEntity<RideResponse> matchAndAssignDriver(@PathVariable Long id) {
        RideResponse response = rideService.matchAndAssignDriver(id);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/accept")
    public ResponseEntity<RideResponse> acceptRide(Principal principal, @PathVariable Long id) {
        RideResponse response = rideService.acceptRide(principal.getName(), id);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<RideResponse> rejectRide(Principal principal, @PathVariable Long id) {
        RideResponse response = rideService.rejectRide(principal.getName(), id);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<RideResponse> startRide(Principal principal, @PathVariable Long id) {
        RideResponse response = rideService.startRide(principal.getName(), id);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<RideResponse> completeRide(Principal principal, @PathVariable Long id) {
        RideResponse response = rideService.completeRide(principal.getName(), id);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<RideResponse> cancelRide(Principal principal, @PathVariable Long id) {
        RideResponse response = rideService.cancelRide(id, principal.getName());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RideResponse> trackRideStatus(@PathVariable Long id) {
        RideResponse response = rideService.trackRideStatus(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<RideResponse>> getAllRides() {
        List<RideResponse> response = rideService.getAllRides();
        return ResponseEntity.ok(response);
    }
}
