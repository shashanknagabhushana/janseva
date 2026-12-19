package com.janseva.repository;

import com.janseva.entity.FpsStock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import javax.persistence.LockModeType;
import java.util.Optional;

public interface FpsStockRepository extends JpaRepository<FpsStock, Integer> {

    Optional<FpsStock> findFirstByFpsUserIdOrderByStockIdAsc(Integer fpsUserId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from FpsStock s where s.fpsUserId = :fpsUserId")
    Optional<FpsStock> findForUpdateByFpsUserId(@Param("fpsUserId") Integer fpsUserId);
}
