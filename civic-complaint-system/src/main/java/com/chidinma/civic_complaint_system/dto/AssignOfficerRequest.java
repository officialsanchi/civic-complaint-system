package com.chidinma.civic_complaint_system.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssignOfficerRequest {
    @NotNull
    private Long officerId;
}
