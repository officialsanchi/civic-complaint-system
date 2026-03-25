package com.chidinma.civic_complaint_system.controller;

import com.chidinma.civic_complaint_system.dto.ComplaintResponse;
import com.chidinma.civic_complaint_system.dto.CreateComplaintRequest;
import com.chidinma.civic_complaint_system.entity.User;
import com.chidinma.civic_complaint_system.service.ComplaintService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<ComplaintResponse> createComplaint(
            @AuthenticationPrincipal User user,
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("category") String category,
            @RequestParam("address") String address,
            @RequestParam(value = "latitude", required = false) Double latitude,
            @RequestParam(value = "longitude", required = false) Double longitude,
            @RequestParam(value = "images", required = false) List<MultipartFile> images) {

        CreateComplaintRequest request = new CreateComplaintRequest();
        request.setTitle(title);
        request.setDescription(description);
        request.setCategory(category);
        request.setAddress(address);
        request.setLatitude(latitude);
        request.setLongitude(longitude);
        request.setImages(images);

        return ResponseEntity.ok(complaintService.createComplaint(user.getId(), request));
    }

    @GetMapping("/my-complaints")
    public ResponseEntity<List<ComplaintResponse>> getMyComplaints(
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(complaintService.getUserComplaints(user.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ComplaintResponse> getComplaint(@PathVariable Long id) {
        return ResponseEntity.ok(complaintService.getComplaint(id));
    }
}
