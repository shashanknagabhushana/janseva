package com.janseva.repository;

import com.janseva.entity.StockAllocation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockAllocationRepository extends JpaRepository<StockAllocation, Integer> {
}
