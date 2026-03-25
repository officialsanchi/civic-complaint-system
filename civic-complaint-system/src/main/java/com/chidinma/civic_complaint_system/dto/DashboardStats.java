package com.chidinma.civic_complaint_system.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class DashboardStats {
    private long totalComplaints;
    private long pendingCount;
    private long inProgressCount;
    private long resolvedCount;
    private long rejectedCount;
    private List<CategoryStats> byCategory;
    private List<DailyStats> last7Days;
}
