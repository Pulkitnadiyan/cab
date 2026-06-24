package com.cabgo.repository;

import com.cabgo.entity.Driver;
import com.cabgo.enums.DriverStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DriverRepository extends JpaRepository<Driver, Long> {
    Optional<Driver> findByUserId(Long userId);
    Optional<Driver> findByUserEmail(String email);
    List<Driver> findAllByStatusAndVehicleIsNotNull(DriverStatus status);
    long countByStatus(DriverStatus status);
}
