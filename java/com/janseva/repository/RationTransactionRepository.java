package com.janseva.repository;

import com.janseva.entity.RationTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RationTransactionRepository extends JpaRepository<RationTransaction, Integer> {

    boolean existsByBeneficiaryIdAndCollectionMonth(Integer beneficiaryId, String collectionMonth);

    long countByBeneficiaryIdAndCollectionMonth(Integer beneficiaryId, String collectionMonth);

    long countByCollectionMonth(String collectionMonth);

    List<RationTransaction> findByBeneficiaryIdOrderByIssuedDateDesc(Integer beneficiaryId);

    List<RationTransaction> findAllByOrderByIssuedDateDesc();

    Optional<RationTransaction> findFirstByBeneficiaryIdOrderByTransactionIdDesc(Integer beneficiaryId);

    /**
     * Legacy rows written before collection_month existed are still protected by
     * this calendar check. New rows are additionally protected by a database
     * unique key on (beneficiary_id, collection_month).
     */
    @Query("select count(t) from RationTransaction t where t.beneficiaryId = :beneficiaryId "
            + "and t.collectionMonth is null "
            + "and year(t.issuedDate) = :year and month(t.issuedDate) = :month")
    long countLegacyRowsForMonth(@Param("beneficiaryId") Integer beneficiaryId,
                                 @Param("year") int year,
                                 @Param("month") int month);
}
