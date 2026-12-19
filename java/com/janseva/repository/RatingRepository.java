package com.janseva.repository;

import com.janseva.entity.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RatingRepository extends JpaRepository<Rating, Integer> {

    Optional<Rating> findFirstByBeneficiaryIdAndTargetTypeAndTargetId(
            Integer beneficiaryId, String targetType, Integer targetId);

    List<Rating> findAllByOrderByRatingIdDesc();

    @Query("select avg(r.rating) from Rating r where r.targetType = :targetType and r.targetId = :targetId")
    Double averageForTarget(@Param("targetType") String targetType, @Param("targetId") Integer targetId);

    long countByTargetTypeAndTargetId(String targetType, Integer targetId);
}
