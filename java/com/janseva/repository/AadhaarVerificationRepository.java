package com.janseva.repository;

import com.janseva.entity.AadhaarVerification;
import com.janseva.entity.VerificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AadhaarVerificationRepository extends JpaRepository<AadhaarVerification, Integer> {

    Optional<AadhaarVerification> findFirstByBeneficiaryIdOrderByVerificationIdDesc(Integer beneficiaryId);

    List<AadhaarVerification> findByVerificationStatusOrderByVerificationIdAsc(VerificationStatus status);

    long countByVerificationStatus(VerificationStatus status);
}
