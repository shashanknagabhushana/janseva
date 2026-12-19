package com.janseva.repository;

import com.janseva.entity.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComplaintRepository extends JpaRepository<Complaint, Integer> {

    List<Complaint> findByBeneficiaryIdOrderByComplaintIdDesc(Integer beneficiaryId);

    List<Complaint> findAllByOrderByComplaintIdDesc();

    List<Complaint> findByStatusOrderByComplaintIdDesc(String status);

    long countByStatus(String status);
}
