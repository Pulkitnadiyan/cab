package com.cabgo.service;

import com.cabgo.dto.request.VehicleRequest;
import com.cabgo.dto.response.VehicleResponse;

import java.util.List;

public interface VehicleService {
    VehicleResponse addVehicle(VehicleRequest vehicleRequest);
    VehicleResponse updateVehicle(Long id, VehicleRequest vehicleRequest);
    void deleteVehicle(Long id);
    VehicleResponse assignVehicleToDriver(Long vehicleId, Long driverId);
    VehicleResponse getVehicleDetails(Long id);
    List<VehicleResponse> getAllVehicles();
}
