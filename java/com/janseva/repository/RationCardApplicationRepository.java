package com.janseva.repository;

import com.janseva.entity.RationCardApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RationCardApplicationRepository extends JpaRepository<RationCardApplication, Integer> {

    Optional<RationCardApplication> findFirstByBeneficiaryIdOrderByApplicationIdDesc(Integer beneficiaryId);

    List<RationCardApplication> findByStatusOrderByApplicationIdAsc(String status);

    List<RationCardApplication> findAllByOrderByApplicationIdDesc();

    long countByStatus(String status);

    boolean existsByBeneficiaryIdAndStatus(Integer beneficiaryId, String status);
}
