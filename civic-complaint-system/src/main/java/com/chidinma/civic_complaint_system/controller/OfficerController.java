package com.chidinma.civic_complaint_system.controller;

import com.chidinma.civic_complaint_system.dto.ComplaintResponse;
import com.chidinma.civic_complaint_system.dto.UpdateStatusRequest;
import com.chidinma.civic_complaint_system.service.ComplaintService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/officer")
@PreAuthorize("hasAnyRole('OFFICER', 'DEPARTMENT_HEAD', 'ADMIN')")
public class OfficerController {
    private final ComplaintService complaintService;

    public OfficerController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @PostMapping("/complaints/{id}/status")
    public ResponseEntity<ComplaintResponse> updateStatus(
            @PathVariable Long id,
            @RequestBody UpdateStatusRequest request,
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User user) {

        // Get user ID from authentication
        Long userId = getUserIdFromEmail(user.getUsername());
        return ResponseEntity.ok(complaintService.updateStatus(id, request, userId));
    }

    private Long getUserIdFromEmail(String email) {
        // Implementation to get user ID from email
        return 1L; // Placeholder
    }
}
