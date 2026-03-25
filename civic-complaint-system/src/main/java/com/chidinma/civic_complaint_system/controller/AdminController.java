package com.chidinma.civic_complaint_system.controller;

import com.chidinma.civic_complaint_system.dto.AssignOfficerRequest;
import com.chidinma.civic_complaint_system.dto.ComplaintResponse;
import com.chidinma.civic_complaint_system.dto.DashboardStats;
import com.chidinma.civic_complaint_system.enums.ComplaintStatus;
import com.chidinma.civic_complaint_system.service.ComplaintService;
import com.chidinma.civic_complaint_system.service.DashboardService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final ComplaintService complaintService;
    private final DashboardService dashboardService;

    public AdminController(ComplaintService complaintService, DashboardService dashboardService) {
        this.complaintService = complaintService;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardStats> getDashboardStats() {
        return ResponseEntity.ok(dashboardService.getStatistics());
    }

    @GetMapping("/complaints")
    public ResponseEntity<Page<ComplaintResponse>> getAllComplaints(
            @RequestParam(required = false) ComplaintStatus status,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Long officerId,
            Pageable pageable) {
        return ResponseEntity.ok(complaintService.getAllComplaints(status, category, officerId, pageable));
    }

    @PostMapping("/complaints/{id}/assign")
    public ResponseEntity<ComplaintResponse> assignOfficer(
            @PathVariable Long id,
            @RequestBody AssignOfficerRequest request) {
        return ResponseEntity.ok(complaintService.assignOfficer(id, request.getOfficerId()));
    }
}
