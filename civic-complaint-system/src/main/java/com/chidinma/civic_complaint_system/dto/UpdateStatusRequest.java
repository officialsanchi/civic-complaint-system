package com.chidinma.civic_complaint_system.dto;

import com.chidinma.civic_complaint_system.enums.ComplaintStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateStatusRequest {
    @NotNull
    private ComplaintStatus newStatus;

    @Size(max = 1000)
    private String comment;
}
