package com.cabgo.dto.request;

import com.cabgo.enums.VehicleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleRequest {

    @NotBlank(message = "License plate is required")
    @Size(min = 4, max = 15, message = "License plate must be between 4 and 15 characters")
    private String licensePlate;

    @NotBlank(message = "Model is required")
    private String model;

    @NotBlank(message = "Color is required")
    private String color;

    @NotNull(message = "Vehicle type is required")
    private VehicleType type;
}
