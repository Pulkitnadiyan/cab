package com.cabgo.controller;

import com.cabgo.dto.request.AuthRequest;
import com.cabgo.dto.request.DriverRegisterRequest;
import com.cabgo.dto.request.RegisterRequest;
import com.cabgo.dto.response.DriverResponse;
import com.cabgo.dto.response.JwtResponse;
import com.cabgo.dto.response.UserResponse;
import com.cabgo.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<JwtResponse> authenticateUser(@Valid @RequestBody AuthRequest authRequest) {
        JwtResponse jwtResponse = authService.login(authRequest);
        return ResponseEntity.ok(jwtResponse);
    }

    @PostMapping("/register/user")
    public ResponseEntity<UserResponse> registerUser(@Valid @RequestBody RegisterRequest registerRequest) {
        UserResponse userResponse = authService.registerUser(registerRequest);
        return new ResponseEntity<>(userResponse, HttpStatus.CREATED);
    }

    @PostMapping("/register/driver")
    public ResponseEntity<DriverResponse> registerDriver(@Valid @RequestBody DriverRegisterRequest driverRegisterRequest) {
        DriverResponse driverResponse = authService.registerDriver(driverRegisterRequest);
        return new ResponseEntity<>(driverResponse, HttpStatus.CREATED);
    }

    @PostMapping("/refresh")
    public ResponseEntity<JwtResponse> refreshAuthToken(@RequestParam String token) {
        JwtResponse jwtResponse = authService.refreshToken(token);
        return ResponseEntity.ok(jwtResponse);
    }
}
