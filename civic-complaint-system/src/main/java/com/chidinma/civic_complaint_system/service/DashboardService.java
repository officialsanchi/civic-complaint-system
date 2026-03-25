package com.chidinma.civic_complaint_system.service;

import com.chidinma.civic_complaint_system.dto.CategoryStats;
import com.chidinma.civic_complaint_system.dto.DashboardStats;
import com.chidinma.civic_complaint_system.enums.ComplaintStatus;
import com.chidinma.civic_complaint_system.repository.ComplaintRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DashboardService {
    private final ComplaintRepository complaintRepository;

    public DashboardService(ComplaintRepository complaintRepository) {
        this.complaintRepository = complaintRepository;
    }

    public DashboardStats getStatistics() {
        long total = complaintRepository.count();
        long pending = complaintRepository.countByStatus(ComplaintStatus.PENDING);
        long inProgress = complaintRepository.countByStatus(ComplaintStatus.IN_PROGRESS);
        long resolved = complaintRepository.countByStatus(ComplaintStatus.RESOLVED);
        long rejected = complaintRepository.countByStatus(ComplaintStatus.REJECTED);

        List<Object[]> categoryData = complaintRepository.countByCategory();
        List<CategoryStats> categoryStats = categoryData.stream()
                .map(obj -> CategoryStats.builder()
                        .category((String) obj[0])
                        .count((Long) obj[1])
                        .percentage(total > 0 ? ((Long) obj[1] * 100.0) / total : 0)
                        .build())
                .collect(Collectors.toList());

        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        List<Object[]> dailyData = complaintRepository.countByDateSince(sevenDaysAgo);

        return DashboardStats.builder()
                .totalComplaints(total)
                .pendingCount(pending)
                .inProgressCount(inProgress)
                .resolvedCount(resolved)
                .rejectedCount(rejected)
                .byCategory(categoryStats)
                .build();
    }
}
