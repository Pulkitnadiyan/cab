package com.cabgo.repository;

import com.cabgo.entity.Ride;
import com.cabgo.enums.RideStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RideRepository extends JpaRepository<Ride, Long> {
    List<Ride> findByPassengerId(Long passengerId);
    List<Ride> findByDriverId(Long driverId);
    List<Ride> findByPassengerEmail(String email);
    List<Ride> findByDriverUserEmail(String email);
    long countByStatus(RideStatus status);
}
