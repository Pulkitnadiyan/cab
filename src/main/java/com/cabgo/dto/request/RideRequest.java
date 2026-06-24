package com.cabgo.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RideRequest {

    @NotNull(message = "Source latitude is required")
    private Double sourceLatitude;

    @NotNull(message = "Source longitude is required")
    private Double sourceLongitude;

    @NotNull(message = "Destination latitude is required")
    private Double destinationLatitude;

    @NotNull(message = "Destination longitude is required")
    private Double destinationLongitude;

    @NotBlank(message = "Source address is required")
    private String sourceAddress;

    @NotBlank(message = "Destination address is required")
    private String destinationAddress;
}
