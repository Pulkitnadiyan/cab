package com.cabgo.service.impl;

import com.cabgo.dto.request.VehicleRequest;
import com.cabgo.dto.response.VehicleResponse;
import com.cabgo.entity.Driver;
import com.cabgo.entity.Vehicle;
import com.cabgo.exception.BadRequestException;
import com.cabgo.exception.ResourceNotFoundException;
import com.cabgo.mapper.DtoMapper;
import com.cabgo.repository.DriverRepository;
import com.cabgo.repository.VehicleRepository;
import com.cabgo.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class VehicleServiceImpl implements VehicleService {

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private DriverRepository driverRepository;

    @Override
    @Transactional
    public VehicleResponse addVehicle(VehicleRequest vehicleRequest) {
        if (vehicleRepository.existsByLicensePlate(vehicleRequest.getLicensePlate())) {
            throw new BadRequestException("Vehicle with license plate already exists!");
        }

        Vehicle vehicle = Vehicle.builder()
                .licensePlate(vehicleRequest.getLicensePlate())
                .model(vehicleRequest.getModel())
                .color(vehicleRequest.getColor())
                .type(vehicleRequest.getType())
                .build();

        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        return DtoMapper.toVehicleResponse(savedVehicle);
    }

    @Override
    @Transactional
    public VehicleResponse updateVehicle(Long id, VehicleRequest vehicleRequest) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));

        // Check if updating to a license plate that is already in use by another vehicle
        vehicleRepository.findByLicensePlate(vehicleRequest.getLicensePlate())
                .ifPresent(v -> {
                    if (!v.getId().equals(id)) {
                        throw new BadRequestException("License plate is already in use by another vehicle!");
                    }
                });

        vehicle.setLicensePlate(vehicleRequest.getLicensePlate());
        vehicle.setModel(vehicleRequest.getModel());
        vehicle.setColor(vehicleRequest.getColor());
        vehicle.setType(vehicleRequest.getType());

        Vehicle updatedVehicle = vehicleRepository.save(vehicle);
        return DtoMapper.toVehicleResponse(updatedVehicle);
    }

    @Override
    @Transactional
    public void deleteVehicle(Long id) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));

        // Unlink from driver first if linked
        if (vehicle.getDriver() != null) {
            Driver driver = vehicle.getDriver();
            driver.setVehicle(null);
            driverRepository.save(driver);
        }

        vehicleRepository.delete(vehicle);
    }

    @Override
    @Transactional
    public VehicleResponse assignVehicleToDriver(Long vehicleId, Long driverId) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + vehicleId));

        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with id: " + driverId));

        // Check if vehicle is already assigned
        if (vehicle.getDriver() != null && !vehicle.getDriver().getId().equals(driverId)) {
            throw new BadRequestException("Vehicle is already assigned to driver: " + vehicle.getDriver().getUser().getName());
        }

        // If driver already has a vehicle, clear it first
        if (driver.getVehicle() != null && !driver.getVehicle().getId().equals(vehicleId)) {
            Driver otherDriver = vehicle.getDriver();
            if (otherDriver != null) {
                otherDriver.setVehicle(null);
                driverRepository.save(otherDriver);
            }
        }

        driver.setVehicle(vehicle);
        driverRepository.save(driver);

        return DtoMapper.toVehicleResponse(vehicle);
    }

    @Override
    public VehicleResponse getVehicleDetails(Long id) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));
        return DtoMapper.toVehicleResponse(vehicle);
    }

    @Override
    public List<VehicleResponse> getAllVehicles() {
        return vehicleRepository.findAll().stream()
                .map(DtoMapper::toVehicleResponse)
                .collect(Collectors.toList());
    }
}
