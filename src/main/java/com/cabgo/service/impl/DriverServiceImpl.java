package com.cabgo.service.impl;

import com.cabgo.dto.response.DriverResponse;
import com.cabgo.dto.response.RideResponse;
import com.cabgo.entity.Driver;
import com.cabgo.entity.Ride;
import com.cabgo.enums.DriverStatus;
import com.cabgo.exception.ResourceNotFoundException;
import com.cabgo.mapper.DtoMapper;
import com.cabgo.repository.DriverRepository;
import com.cabgo.repository.RideRepository;
import com.cabgo.service.DriverService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DriverServiceImpl implements DriverService {

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private RideRepository rideRepository;

    @Override
    public DriverResponse getDriverProfile(String email) {
        Driver driver = driverRepository.findByUserEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with email: " + email));
        return DtoMapper.toDriverResponse(driver);
    }

    @Override
    @Transactional
    public DriverResponse updateStatus(String email, DriverStatus status) {
        Driver driver = driverRepository.findByUserEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with email: " + email));

        driver.setStatus(status);
        Driver updatedDriver = driverRepository.save(driver);
        return DtoMapper.toDriverResponse(updatedDriver);
    }

    @Override
    @Transactional
    public DriverResponse updateLocation(String email, Double latitude, Double longitude) {
        Driver driver = driverRepository.findByUserEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with email: " + email));

        driver.setLatitude(latitude);
        driver.setLongitude(longitude);
        Driver updatedDriver = driverRepository.save(driver);
        return DtoMapper.toDriverResponse(updatedDriver);
    }

    @Override
    public List<RideResponse> getAssignedRides(String email) {
        Driver driver = driverRepository.findByUserEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with email: " + email));

        List<Ride> rides = rideRepository.findByDriverId(driver.getId());
        return rides.stream()
                .map(DtoMapper::toRideResponse)
                .collect(Collectors.toList());
    }

    @Override
    public Double getAverageRating(String email) {
        Driver driver = driverRepository.findByUserEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with email: " + email));
        return driver.getRating();
    }
}
