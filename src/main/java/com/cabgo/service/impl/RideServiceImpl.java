package com.cabgo.service.impl;

import com.cabgo.dto.request.RideRequest;
import com.cabgo.dto.response.RideResponse;
import com.cabgo.entity.*;
import com.cabgo.enums.DriverStatus;
import com.cabgo.enums.PaymentStatus;
import com.cabgo.enums.RideStatus;
import com.cabgo.exception.BadRequestException;
import com.cabgo.exception.ResourceNotFoundException;
import com.cabgo.mapper.DtoMapper;
import com.cabgo.repository.DriverRepository;
import com.cabgo.repository.PaymentRepository;
import com.cabgo.repository.RideRepository;
import com.cabgo.repository.UserRepository;
import com.cabgo.service.RideService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RideServiceImpl implements RideService {

    @Autowired
    private RideRepository rideRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Override
    @Transactional
    public RideResponse createRideRequest(String passengerEmail, RideRequest rideRequest) {
        User passenger = userRepository.findByEmail(passengerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Passenger not found with email: " + passengerEmail));

        // Check for active rides
        List<Ride> passengerRides = rideRepository.findByPassengerEmail(passengerEmail);
        for (Ride ride : passengerRides) {
            if (ride.getStatus() == RideStatus.REQUESTED || ride.getStatus() == RideStatus.ASSIGNED ||
                ride.getStatus() == RideStatus.ACCEPTED || ride.getStatus() == RideStatus.STARTED) {
                throw new BadRequestException("You already have an active ride request or journey!");
            }
        }

        double distance = calculateDistance(
                rideRequest.getSourceLatitude(), rideRequest.getSourceLongitude(),
                rideRequest.getDestinationLatitude(), rideRequest.getDestinationLongitude());

        if (distance <= 0) {
            throw new BadRequestException("Source and destination cannot be the same place!");
        }

        double fare = calculateFare(distance);

        Ride ride = Ride.builder()
                .passenger(passenger)
                .sourceLatitude(rideRequest.getSourceLatitude())
                .sourceLongitude(rideRequest.getSourceLongitude())
                .destinationLatitude(rideRequest.getDestinationLatitude())
                .destinationLongitude(rideRequest.getDestinationLongitude())
                .sourceAddress(rideRequest.getSourceAddress())
                .destinationAddress(rideRequest.getDestinationAddress())
                .distanceKm(distance)
                .fare(fare)
                .status(RideStatus.REQUESTED)
                .build();

        Ride savedRide = rideRepository.save(ride);
        return DtoMapper.toRideResponse(savedRide);
    }

    @Override
    @Transactional
    public RideResponse matchAndAssignDriver(Long rideId) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new ResourceNotFoundException("Ride not found with id: " + rideId));

        if (ride.getStatus() != RideStatus.REQUESTED) {
            throw new BadRequestException("Ride is not in REQUESTED status!");
        }

        List<Driver> availableDrivers = driverRepository.findAllByStatusAndVehicleIsNotNull(DriverStatus.AVAILABLE);

        if (availableDrivers.isEmpty()) {
            throw new ResourceNotFoundException("No available drivers nearby at this moment!");
        }

        Driver nearestDriver = null;
        double minDistance = Double.MAX_VALUE;

        for (Driver driver : availableDrivers) {
            if (driver.getLatitude() == null || driver.getLongitude() == null) {
                continue;
            }
            double dist = calculateDistance(
                    ride.getSourceLatitude(), ride.getSourceLongitude(),
                    driver.getLatitude(), driver.getLongitude());

            if (dist < minDistance) {
                minDistance = dist;
                nearestDriver = driver;
            }
        }

        if (nearestDriver == null) {
            throw new ResourceNotFoundException("No drivers with active coordinates found nearby!");
        }

        nearestDriver.setStatus(DriverStatus.BUSY);
        driverRepository.save(nearestDriver);

        ride.setDriver(nearestDriver);
        ride.setStatus(RideStatus.ASSIGNED);
        Ride updatedRide = rideRepository.save(ride);

        return DtoMapper.toRideResponse(updatedRide);
    }

    @Override
    @Transactional
    public RideResponse acceptRide(String driverEmail, Long rideId) {
        Driver driver = driverRepository.findByUserEmail(driverEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with email: " + driverEmail));

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new ResourceNotFoundException("Ride not found with id: " + rideId));

        if (ride.getStatus() != RideStatus.ASSIGNED) {
            throw new BadRequestException("Ride is not in ASSIGNED status!");
        }

        if (ride.getDriver() == null || !ride.getDriver().getId().equals(driver.getId())) {
            throw new BadRequestException("This ride is not assigned to you!");
        }

        ride.setStatus(RideStatus.ACCEPTED);
        Ride updatedRide = rideRepository.save(ride);
        return DtoMapper.toRideResponse(updatedRide);
    }

    @Override
    @Transactional
    public RideResponse rejectRide(String driverEmail, Long rideId) {
        Driver driver = driverRepository.findByUserEmail(driverEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with email: " + driverEmail));

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new ResourceNotFoundException("Ride not found with id: " + rideId));

        if (ride.getStatus() != RideStatus.ASSIGNED) {
            throw new BadRequestException("Ride is not in ASSIGNED status!");
        }

        if (ride.getDriver() == null || !ride.getDriver().getId().equals(driver.getId())) {
            throw new BadRequestException("This ride is not assigned to you!");
        }

        // Release the driver
        driver.setStatus(DriverStatus.AVAILABLE);
        driverRepository.save(driver);

        // Put ride back to REQUESTED status and clear driver
        ride.setDriver(null);
        ride.setStatus(RideStatus.REQUESTED);
        Ride updatedRide = rideRepository.save(ride);
        return DtoMapper.toRideResponse(updatedRide);
    }

    @Override
    @Transactional
    public RideResponse startRide(String driverEmail, Long rideId) {
        Driver driver = driverRepository.findByUserEmail(driverEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with email: " + driverEmail));

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new ResourceNotFoundException("Ride not found with id: " + rideId));

        if (ride.getStatus() != RideStatus.ACCEPTED) {
            throw new BadRequestException("Ride has not been accepted yet!");
        }

        if (ride.getDriver() == null || !ride.getDriver().getId().equals(driver.getId())) {
            throw new BadRequestException("This ride is not assigned to you!");
        }

        ride.setStatus(RideStatus.STARTED);
        Ride updatedRide = rideRepository.save(ride);
        return DtoMapper.toRideResponse(updatedRide);
    }

    @Override
    @Transactional
    public RideResponse completeRide(String driverEmail, Long rideId) {
        Driver driver = driverRepository.findByUserEmail(driverEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with email: " + driverEmail));

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new ResourceNotFoundException("Ride not found with id: " + rideId));

        if (ride.getStatus() != RideStatus.STARTED) {
            throw new BadRequestException("Ride is not started yet!");
        }

        if (ride.getDriver() == null || !ride.getDriver().getId().equals(driver.getId())) {
            throw new BadRequestException("This ride is not assigned to you!");
        }

        ride.setStatus(RideStatus.COMPLETED);

        // Free the driver
        driver.setStatus(DriverStatus.AVAILABLE);
        driverRepository.save(driver);

        // Create a pending payment
        Payment payment = Payment.builder()
                .ride(ride)
                .amount(ride.getFare())
                .status(PaymentStatus.PENDING)
                .build();
        paymentRepository.save(payment);

        ride.setPayment(payment);
        Ride updatedRide = rideRepository.save(ride);

        return DtoMapper.toRideResponse(updatedRide);
    }

    @Override
    @Transactional
    public RideResponse cancelRide(Long rideId, String userEmail) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new ResourceNotFoundException("Ride not found with id: " + rideId));

        // Authorize: can only cancel if it's the ride passenger or assigned driver
        boolean isPassenger = ride.getPassenger().getEmail().equals(userEmail);
        boolean isDriver = ride.getDriver() != null && ride.getDriver().getUser().getEmail().equals(userEmail);

        if (!isPassenger && !isDriver) {
            throw new BadRequestException("You are not authorized to cancel this ride!");
        }

        if (ride.getStatus() == RideStatus.STARTED || ride.getStatus() == RideStatus.COMPLETED ||
            ride.getStatus() == RideStatus.CANCELLED) {
            throw new BadRequestException("Ride cannot be cancelled at this stage (status: " + ride.getStatus() + ")");
        }

        // Release driver
        if (ride.getDriver() != null) {
            Driver driver = ride.getDriver();
            driver.setStatus(DriverStatus.AVAILABLE);
            driverRepository.save(driver);
        }

        ride.setStatus(RideStatus.CANCELLED);
        Ride updatedRide = rideRepository.save(ride);
        return DtoMapper.toRideResponse(updatedRide);
    }

    @Override
    public RideResponse trackRideStatus(Long rideId) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new ResourceNotFoundException("Ride not found with id: " + rideId));
        return DtoMapper.toRideResponse(ride);
    }

    @Override
    public List<RideResponse> getAllRides() {
        return rideRepository.findAll().stream()
                .map(DtoMapper::toRideResponse)
                .collect(Collectors.toList());
    }

    // Helper: Haversine distance calculator
    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        double earthRadius = 6371.0; // Kilometers
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return earthRadius * c;
    }

    // Helper: Fare Calculator
    private double calculateFare(double distance) {
        double baseFare = 5.00;
        double perKmRate = 2.00;

        // Dynamic surge based on local hours
        int currentHour = LocalTime.now().getHour();
        double surgeMultiplier = 1.0;

        // Peak times: 08:00 - 10:00 (Morning Rush) or 17:00 - 20:00 (Evening Rush)
        if ((currentHour >= 8 && currentHour <= 10) || (currentHour >= 17 && currentHour <= 20)) {
            surgeMultiplier = 1.5;
        }

        // Simulating low driver availability if total available drivers is low
        long availableDriversCount = driverRepository.countByStatus(DriverStatus.AVAILABLE);
        long totalDriversCount = driverRepository.count();

        if (totalDriversCount > 0 && ((double) availableDriversCount / totalDriversCount) < 0.3) {
            surgeMultiplier *= 1.25;
        }

        double rawFare = (baseFare + (distance * perKmRate)) * surgeMultiplier;
        return Math.round(rawFare * 100.0) / 100.0; // round to 2 decimal places
    }
}
