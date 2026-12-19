package com.janseva.repository;

import com.janseva.entity.Beneficiary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import javax.persistence.LockModeType;
import java.util.Optional;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, Integer> {

    Optional<Beneficiary> findFirstByUserId(Integer userId);

    long countByUserId(Integer userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Beneficiary b where b.beneficiaryId = :beneficiaryId")
    Optional<Beneficiary> findForUpdateById(@Param("beneficiaryId") Integer beneficiaryId);
}
