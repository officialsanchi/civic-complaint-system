package com.chidinma.civic_complaint_system.dto;

import com.chidinma.civic_complaint_system.enums.ComplaintStatus;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ComplaintResponse {
    private Long id;
    private String title;
    private String description;
    private ComplaintStatus status;
    private String category;
    private String address;
    private Double latitude;
    private Double longitude;
    private String citizenName;
    private String assignedOfficerName;
    private List<String> imageUrls;
    private String createdAt;
    private String updatedAt;
    private List<StatusUpdateDTO> statusHistory;
    private String resolutionNotes;
}
