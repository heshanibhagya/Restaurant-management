package com.sliit.restaurantmanagement.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Response DTO for GET /api/orders/stats
 * Used to power the two Dashboard charts.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardStatsDto {

    // ── Order Distribution Doughnut Chart ──
    private long dineInCount;
    private long takeawayCount;
    private long deliveryCount;

    // ── Weekly Order Volume Bar Chart ──
    // 7 values: Mon, Tue, Wed, Thu, Fri, Sat, Sun
    private List<Long> weeklyOrders;
    private List<String> weeklyLabels;
}
