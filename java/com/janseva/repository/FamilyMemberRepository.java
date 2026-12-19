package com.janseva.repository;

import com.janseva.entity.FamilyMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FamilyMemberRepository extends JpaRepository<FamilyMember, Integer> {

    List<FamilyMember> findByBeneficiaryIdOrderByMemberIdAsc(Integer beneficiaryId);

    long countByBeneficiaryId(Integer beneficiaryId);

    Optional<FamilyMember> findByMemberIdAndBeneficiaryId(Integer memberId, Integer beneficiaryId);
}
