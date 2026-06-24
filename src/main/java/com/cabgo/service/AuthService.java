package com.cabgo.service;

import com.cabgo.dto.request.AuthRequest;
import com.cabgo.dto.request.DriverRegisterRequest;
import com.cabgo.dto.request.RegisterRequest;
import com.cabgo.dto.response.DriverResponse;
import com.cabgo.dto.response.JwtResponse;
import com.cabgo.dto.response.UserResponse;

public interface AuthService {
    JwtResponse login(AuthRequest authRequest);
    UserResponse registerUser(RegisterRequest registerRequest);
    DriverResponse registerDriver(DriverRegisterRequest driverRegisterRequest);
    JwtResponse refreshToken(String refreshToken);
}
