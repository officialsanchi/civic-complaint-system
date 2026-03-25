package com.chidinma.civic_complaint_system.dto;

import com.chidinma.civic_complaint_system.enums.ComplaintStatus;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class StatusUpdateDTO {
    private ComplaintStatus status;
    private String comment;
    private String updatedBy;
    private String timestamp;
}
