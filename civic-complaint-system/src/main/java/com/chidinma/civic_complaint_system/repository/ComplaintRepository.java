package com.chidinma.civic_complaint_system.repository;

import com.chidinma.civic_complaint_system.entity.Complaint;
import com.chidinma.civic_complaint_system.enums.ComplaintStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.awt.print.Pageable;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    List<Complaint> findByCitizenIdOrderByCreatedAtDesc(Long citizenId);

    Page<Complaint> findByStatus(ComplaintStatus status, Pageable pageable);

    Page<Complaint> findByAssignedOfficerId(Long officerId, Pageable pageable);

    @Query("SELECT c FROM Complaint c WHERE " +
            "(:status IS NULL OR c.status = :status) AND " +
            "(:category IS NULL OR c.category = :category) AND " +
            "(:officerId IS NULL OR c.assignedOfficer.id = :officerId)")
    Page<Complaint> findWithFilters(
            @Param("status") ComplaintStatus status,
            @Param("category") String category,
            @Param("officerId") Long officerId,
            Pageable pageable
    );

    @Query("SELECT c.category, COUNT(c) FROM Complaint c GROUP BY c.category")
    List<Object[]> countByCategory();

    @Query("SELECT DATE(c.createdAt), COUNT(c) FROM Complaint c " +
            "WHERE c.createdAt >= :since GROUP BY DATE(c.createdAt)")
    List<Object[]> countByDateSince(@Param("since") LocalDateTime since);

    long countByStatus(ComplaintStatus status);
}
