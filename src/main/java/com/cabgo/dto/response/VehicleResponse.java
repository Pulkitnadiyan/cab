package com.cabgo.dto.response;

import com.cabgo.enums.VehicleType;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleResponse {
    private Long id;
    private String licensePlate;
    private String model;
    private String color;
    private VehicleType type;
}
