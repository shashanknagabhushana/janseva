package com.janseva.repository;

import com.janseva.entity.FpsDealer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FpsDealerRepository extends JpaRepository<FpsDealer, Integer> {

    Optional<FpsDealer> findFirstByUserId(Integer userId);
}
