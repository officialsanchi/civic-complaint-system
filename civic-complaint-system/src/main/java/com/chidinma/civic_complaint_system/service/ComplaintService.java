package com.chidinma.civic_complaint_system.service;

import com.chidinma.civic_complaint_system.dto.*;
import com.chidinma.civic_complaint_system.entity.*;
import com.chidinma.civic_complaint_system.enums.ComplaintStatus;
import com.chidinma.civic_complaint_system.enums.UserRole;
import com.chidinma.civic_complaint_system.repository.ComplaintRepository;
import com.chidinma.civic_complaint_system.repository.NotificationRepository;
import com.chidinma.civic_complaint_system.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;
@Service
public class ComplaintService {
    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;
    private final FileStorageService fileStorageService;

    public ComplaintService(ComplaintRepository complaintRepository,
                            UserRepository userRepository,
                            NotificationRepository notificationRepository,
                            FileStorageService fileStorageService) {
        this.complaintRepository = complaintRepository;
        this.userRepository = userRepository;
        this.notificationRepository = notificationRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional
    public ComplaintResponse createComplaint(Long citizenId,
                                                           CreateComplaintRequest request) {
        User citizen = userRepository.findById(citizenId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Complaint complaint = Complaint.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .category(request.getCategory())
                .address(request.getAddress())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .citizen(citizen)
                .status(ComplaintStatus.PENDING)
                .build();

        // Handle image uploads
        if (request.getImages() != null && !request.getImages().isEmpty()) {
            for (MultipartFile file : request.getImages()) {
                if (!file.isEmpty()) {
                    String fileName = fileStorageService.storeFile(file);
                    ComplaintImage image = ComplaintImage.builder()
                            .fileName(file.getOriginalFilename())
                            .filePath(fileName)
                            .fileType(file.getContentType())
                            .fileSize(file.getSize())
                            .build();
                    complaint.addImage(image);
                }
            }
        }

        // Add initial status history
        StatusUpdate initialUpdate = StatusUpdate.builder()
                .status(ComplaintStatus.PENDING)
                .comment("Complaint submitted successfully")
                .updatedBy(citizen)
                .build();
        complaint.addStatusUpdate(initialUpdate);

        Complaint saved = complaintRepository.save(complaint);

        // Notify admins
        notifyAdminsAboutNewComplaint(saved);

        return mapToResponse(saved);
    }

    public List<ComplaintResponse> getUserComplaints(Long userId) {
        return complaintRepository.findByCitizenIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public ComplaintResponse getComplaint(Long id) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));
        return mapToResponse(complaint);
    }

    public Page<ComplaintResponse> getAllComplaints(ComplaintStatus status,
                                                    String category,
                                                    Long officerId,
                                                    Pageable pageable) {
        return complaintRepository.findWithFilters(status, category, officerId, (java.awt.print.Pageable) pageable)
                .map(this::mapToResponse);
    }

    @Transactional
    public ComplaintResponse updateStatus(Long complaintId,
                                                        UpdateStatusRequest request,
                                                        Long updatedById) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));

        User updatedBy = userRepository.findById(updatedById)
                .orElseThrow(() -> new RuntimeException("User not found"));

        ComplaintStatus oldStatus = complaint.getStatus();
        complaint.setStatus(request.getNewStatus());

        if (request.getNewStatus() == ComplaintStatus.RESOLVED) {
            complaint.setResolvedAt(java.time.LocalDateTime.now());
        }

        StatusUpdate update = StatusUpdate.builder()
                .status(request.getNewStatus())
                .comment(request.getComment())
                .updatedBy(updatedBy)
                .build();
        complaint.addStatusUpdate(update);

        Complaint saved = complaintRepository.save(complaint);

        // Notify citizen
        createNotification(
                complaint.getCitizen(),
                "Complaint Status Updated",
                String.format("Your complaint '%s' status changed from %s to %s",
                        complaint.getTitle(), oldStatus, request.getNewStatus()),
                "STATUS_UPDATE",
                complaint.getId()
        );

        return mapToResponse(saved);
    }

    @Transactional
    public ComplaintResponse assignOfficer(Long complaintId, Long officerId) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));

        User officer = userRepository.findById(officerId)
                .orElseThrow(() -> new RuntimeException("Officer not found"));

        if (officer.getRole() != UserRole.OFFICER && officer.getRole() != UserRole.DEPARTMENT_HEAD) {
            throw new RuntimeException("User is not an officer");
        }

        complaint.setAssignedOfficer(officer);

        if (complaint.getStatus() == ComplaintStatus.PENDING) {
            complaint.setStatus(ComplaintStatus.IN_PROGRESS);

            StatusUpdate update = StatusUpdate.builder()
                    .status(ComplaintStatus.IN_PROGRESS)
                    .comment("Assigned to officer: " + officer.getFullName())
                    .updatedBy(officer)
                    .build();
            complaint.addStatusUpdate(update);
        }

        Complaint saved = complaintRepository.save(complaint);

        // Notify officer
        createNotification(
                officer,
                "New Assignment",
                String.format("You have been assigned to complaint: %s", complaint.getTitle()),
                "ASSIGNMENT",
                complaint.getId()
        );

        // Notify citizen
        createNotification(
                complaint.getCitizen(),
                "Officer Assigned",
                String.format("Officer %s has been assigned to your complaint", officer.getFullName()),
                "ASSIGNMENT",
                complaint.getId()
        );

        return mapToResponse(saved);
    }

    private void notifyAdminsAboutNewComplaint(Complaint complaint) {
        List<User> admins = userRepository.findByRole(UserRole.ADMIN);
        for (User admin : admins) {
            createNotification(
                    admin,
                    "New Complaint Submitted",
                    String.format("New complaint in %s: %s", complaint.getCategory(), complaint.getTitle()),
                    "NEW_COMPLAINT",
                    complaint.getId()
            );
        }
    }

    private void createNotification(User user, String title, String message, String type, Long referenceId) {
        Notification notification = Notification.builder()
                .user(user)
                .title(title)
                .message(message)
                .type(type)
                .referenceId(referenceId)
                .read(false)
                .build();
        notificationRepository.save(notification);
    }

    private ComplaintResponse mapToResponse(Complaint complaint) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        List<String> imageUrls = complaint.getImages().stream()
                .map(img -> "/uploads/complaints/" + img.getFilePath())
                .collect(Collectors.toList());

        List<StatusUpdateDTO> history = complaint.getStatusHistory().stream()
                .map(u -> StatusUpdateDTO.builder()
                        .status(u.getStatus())
                        .comment(u.getComment())
                        .updatedBy(u.getUpdatedBy() != null ? u.getUpdatedBy().getFullName() : "System")
                        .timestamp(u.getCreatedAt().format(formatter))
                        .build())
                .collect(Collectors.toList());

        return ComplaintResponse.builder()
                .id(complaint.getId())
                .title(complaint.getTitle())
                .description(complaint.getDescription())
                .status(complaint.getStatus())
                .category(complaint.getCategory())
                .address(complaint.getAddress())
                .latitude(complaint.getLatitude())
                .longitude(complaint.getLongitude())
                .citizenName(complaint.getCitizen().getFullName())
                .assignedOfficerName(complaint.getAssignedOfficer() != null ?
                        complaint.getAssignedOfficer().getFullName() : null)
                .imageUrls(imageUrls)
                .createdAt(complaint.getCreatedAt().format(formatter))
                .updatedAt(complaint.getUpdatedAt().format(formatter))
                .statusHistory(history)
                .resolutionNotes(complaint.getResolutionNotes())
                .build();
    }
}
