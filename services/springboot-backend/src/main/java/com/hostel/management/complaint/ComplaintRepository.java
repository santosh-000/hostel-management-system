package com.hostel.management.complaint;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplaintRepository extends JpaRepository<Complaint, String> {
    List<Complaint> findByUserEmailIgnoreCaseOrderByCreatedAtDesc(String email);
}
