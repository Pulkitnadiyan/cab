package com.cabgo.service;

import com.cabgo.dto.request.ProfileUpdateRequest;
import com.cabgo.dto.response.RideResponse;
import com.cabgo.dto.response.UserResponse;

import java.util.List;

public interface UserService {
    UserResponse getProfile(String email);
    UserResponse updateProfile(String email, ProfileUpdateRequest profileUpdateRequest);
    List<RideResponse> getRideHistory(String email);
}
