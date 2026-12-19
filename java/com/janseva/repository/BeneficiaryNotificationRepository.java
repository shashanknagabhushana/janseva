package com.janseva.repository;

import com.janseva.entity.BeneficiaryNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BeneficiaryNotificationRepository extends JpaRepository<BeneficiaryNotification, Integer> {
    List<BeneficiaryNotification> findTop20ByBeneficiaryIdOrderByCreatedAtDesc(Integer beneficiaryId);
    List<BeneficiaryNotification> findByBeneficiaryIdOrderByCreatedAtDesc(Integer beneficiaryId);
    long countByBeneficiaryIdAndReadStatus(
        Integer beneficiaryId, Byte readStatus);
}
