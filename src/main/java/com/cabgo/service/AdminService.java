package com.cabgo.service;

import com.cabgo.dto.response.StatsResponse;
import com.cabgo.dto.response.UserResponse;
import com.cabgo.dto.response.DriverResponse;
import com.cabgo.dto.response.RideResponse;

import java.util.List;

public interface AdminService {
    StatsResponse getPlatformStats();
    List<UserResponse> getAllUsers();
    List<DriverResponse> getAllDrivers();
    void deleteUser(Long userId);
    void deleteDriver(Long driverId);
}
