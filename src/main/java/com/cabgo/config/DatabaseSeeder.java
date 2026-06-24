package com.cabgo.config;

import com.cabgo.entity.Driver;
import com.cabgo.entity.Role;
import com.cabgo.entity.User;
import com.cabgo.entity.Vehicle;
import com.cabgo.enums.DriverStatus;
import com.cabgo.enums.RoleType;
import com.cabgo.enums.VehicleType;
import com.cabgo.repository.DriverRepository;
import com.cabgo.repository.RoleRepository;
import com.cabgo.repository.UserRepository;
import com.cabgo.repository.VehicleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseSeeder.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        logger.info("Initializing CabGo database seed data...");

        // 1. Seed Roles
        Role adminRole = getOrCreateRole(RoleType.ROLE_ADMIN);
        Role userRole = getOrCreateRole(RoleType.ROLE_USER);
        Role driverRole = getOrCreateRole(RoleType.ROLE_DRIVER);

        // 2. Seed Admin User
        if (!userRepository.existsByEmail("admin@cabgo.com")) {
            Set<Role> adminRoles = new HashSet<>();
            adminRoles.add(adminRole);
            User admin = User.builder()
                    .name("Platform Admin")
                    .email("admin@cabgo.com")
                    .password(passwordEncoder.encode("admin123"))
                    .phone("1234567890")
                    .roles(adminRoles)
                    .build();
            userRepository.save(admin);
            logger.info("Seeded Admin user: admin@cabgo.com / admin123");
        }

        // 3. Seed Passenger (User)
        if (!userRepository.existsByEmail("passenger@cabgo.com")) {
            Set<Role> passengerRoles = new HashSet<>();
            passengerRoles.add(userRole);
            User passenger = User.builder()
                    .name("John Passenger")
                    .email("passenger@cabgo.com")
                    .password(passwordEncoder.encode("user123"))
                    .phone("9876543210")
                    .roles(passengerRoles)
                    .build();
            userRepository.save(passenger);
            logger.info("Seeded Passenger user: passenger@cabgo.com / user123");
        }

        // 4. Seed Driver
        if (!userRepository.existsByEmail("driver@cabgo.com")) {
            Set<Role> driverUserRoles = new HashSet<>();
            driverUserRoles.add(driverRole);
            User driverUser = User.builder()
                    .name("Robert Driver")
                    .email("driver@cabgo.com")
                    .password(passwordEncoder.encode("driver123"))
                    .phone("5551234567")
                    .roles(driverUserRoles)
                    .build();
            User savedDriverUser = userRepository.save(driverUser);

            // Create Driver entity
            Driver driver = Driver.builder()
                    .user(savedDriverUser)
                    .licenseNumber("DL-9876543")
                    .rating(5.0)
                    .status(DriverStatus.AVAILABLE)
                    .latitude(37.7749) // Default coordinate (San Francisco)
                    .longitude(-122.4194)
                    .build();
            Driver savedDriver = driverRepository.save(driver);
            logger.info("Seeded Driver user: driver@cabgo.com / driver123");

            // 5. Seed Vehicle and Link to Driver
            if (!vehicleRepository.existsByLicensePlate("CAB-GO-999")) {
                Vehicle vehicle = Vehicle.builder()
                        .licensePlate("CAB-GO-999")
                        .model("Toyota Camry")
                        .color("Midnight Black")
                        .type(VehicleType.SEDAN)
                        .build();
                Vehicle savedVehicle = vehicleRepository.save(vehicle);

                savedDriver.setVehicle(savedVehicle);
                driverRepository.save(savedDriver);
                logger.info("Seeded Vehicle 'CAB-GO-999' and assigned to Driver driver@cabgo.com");
            }
        }

        logger.info("CabGo database initialization completed successfully.");
    }

    private Role getOrCreateRole(RoleType roleType) {
        return roleRepository.findByName(roleType)
                .orElseGet(() -> roleRepository.save(Role.builder().name(roleType).build()));
    }
}
