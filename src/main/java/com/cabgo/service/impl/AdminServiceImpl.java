package com.cabgo.service.impl;

import com.cabgo.dto.response.DriverResponse;
import com.cabgo.dto.response.StatsResponse;
import com.cabgo.dto.response.UserResponse;
import com.cabgo.entity.Driver;
import com.cabgo.entity.Payment;
import com.cabgo.entity.User;
import com.cabgo.enums.DriverStatus;
import com.cabgo.enums.PaymentStatus;
import com.cabgo.enums.RideStatus;
import com.cabgo.exception.ResourceNotFoundException;
import com.cabgo.mapper.DtoMapper;
import com.cabgo.repository.DriverRepository;
import com.cabgo.repository.PaymentRepository;
import com.cabgo.repository.RideRepository;
import com.cabgo.repository.UserRepository;
import com.cabgo.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private RideRepository rideRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Override
    public StatsResponse getPlatformStats() {
        long totalUsers = userRepository.count();
        long totalDrivers = driverRepository.count();
        long totalAvailableDrivers = driverRepository.countByStatus(DriverStatus.AVAILABLE);
        long totalRides = rideRepository.count();
        long totalCompletedRides = rideRepository.countByStatus(RideStatus.COMPLETED);

        double totalRevenue = paymentRepository.findAll().stream()
                .filter(payment -> payment.getStatus() == PaymentStatus.COMPLETED)
                .mapToDouble(Payment::getAmount)
                .sum();

        totalRevenue = Math.round(totalRevenue * 100.0) / 100.0;

        return StatsResponse.builder()
                .totalUsers(totalUsers)
                .totalDrivers(totalDrivers)
                .totalAvailableDrivers(totalAvailableDrivers)
                .totalRides(totalRides)
                .totalCompletedRides(totalCompletedRides)
                .totalRevenue(totalRevenue)
                .build();
    }

    @Override
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(DtoMapper::toUserResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<DriverResponse> getAllDrivers() {
        return driverRepository.findAll().stream()
                .map(DtoMapper::toDriverResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        // If user is also a driver, delete driver record first
        driverRepository.findByUserId(userId).ifPresent(driver -> {
            deleteDriver(driver.getId());
        });

        userRepository.delete(user);
    }

    @Override
    @Transactional
    public void deleteDriver(Long driverId) {
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with id: " + driverId));

        // Unlink vehicle
        if (driver.getVehicle() != null) {
            driver.setVehicle(null);
            driverRepository.save(driver);
        }

        driverRepository.delete(driver);
    }
}
