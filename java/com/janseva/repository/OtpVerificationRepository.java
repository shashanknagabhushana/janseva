package com.janseva.repository;

import com.janseva.entity.OtpVerification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface OtpVerificationRepository extends JpaRepository<OtpVerification, Integer> {

    Optional<OtpVerification> findFirstByEmailIgnoreCaseAndPurposeAndStatusOrderByOtpIdDesc(
            String email, String purpose, String status);

    long countByEmailIgnoreCaseAndPurposeAndCreatedTimeAfter(
            String email, String purpose, LocalDateTime after);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update OtpVerification o set o.status = :newStatus "
            + "where o.email = :email and o.purpose = :purpose and o.status = 'PENDING'")
    int expirePending(@Param("email") String email,
                      @Param("purpose") String purpose,
                      @Param("newStatus") String newStatus);

    Optional<OtpVerification> findFirstByEmailIgnoreCaseOrderByOtpIdDesc(String email);
}
