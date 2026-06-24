package com.cabgo.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StatsResponse {
    private Long totalUsers;
    private Long totalDrivers;
    private Long totalAvailableDrivers;
    private Long totalRides;
    private Long totalCompletedRides;
    private Double totalRevenue;
}
