package com.chidinma.civic_complaint_system.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DailyStats {
    private String date;
    private long submitted;
    private long resolved;
}
