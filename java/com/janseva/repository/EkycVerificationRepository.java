package com.janseva.repository;

import com.janseva.entity.EkycVerification;
import com.janseva.entity.VerificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EkycVerificationRepository extends JpaRepository<EkycVerification, Integer> {

    Optional<EkycVerification> findFirstByBeneficiaryIdOrderByEkycIdDesc(Integer beneficiaryId);

    List<EkycVerification> findByStatusOrderByEkycIdAsc(VerificationStatus status);

    long countByStatus(VerificationStatus status);
}
