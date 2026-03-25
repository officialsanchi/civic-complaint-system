package com.chidinma.civic_complaint_system.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CategoryStats {
    private String category;
    private long count;
    private double percentage;
}
