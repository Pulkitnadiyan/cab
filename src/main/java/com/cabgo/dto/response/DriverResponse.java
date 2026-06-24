package com.cabgo.dto.response;

import com.cabgo.enums.DriverStatus;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DriverResponse {
    private Long id;
    private UserResponse user;
    private String licenseNumber;
    private Double rating;
    private DriverStatus status;
    private Double latitude;
    private Double longitude;
    private VehicleResponse vehicle;
}
