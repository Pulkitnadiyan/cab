package com.cabgo.controller;

import com.cabgo.dto.request.ProfileUpdateRequest;
import com.cabgo.dto.response.RideResponse;
import com.cabgo.dto.response.UserResponse;
import com.cabgo.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/profile")
    public ResponseEntity<UserResponse> getProfile(Principal principal) {
        UserResponse profile = userService.getProfile(principal.getName());
        return ResponseEntity.ok(profile);
    }

    @PutMapping("/profile")
    public ResponseEntity<UserResponse> updateProfile(Principal principal, @Valid @RequestBody ProfileUpdateRequest profileUpdateRequest) {
        UserResponse updatedProfile = userService.updateProfile(principal.getName(), profileUpdateRequest);
        return ResponseEntity.ok(updatedProfile);
    }

    @GetMapping("/rides")
    public ResponseEntity<List<RideResponse>> getRideHistory(Principal principal) {
        List<RideResponse> rideHistory = userService.getRideHistory(principal.getName());
        return ResponseEntity.ok(rideHistory);
    }
}
