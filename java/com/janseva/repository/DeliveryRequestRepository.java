package com.janseva.repository;

import com.janseva.entity.DeliveryRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import javax.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

public interface DeliveryRequestRepository extends JpaRepository<DeliveryRequest, Integer> {

    List<DeliveryRequest> findAllByOrderByDeliveryIdDesc();

    List<DeliveryRequest> findByDeliveryPersonIdOrderByDeliveryIdDesc(Integer deliveryPersonId);

    List<DeliveryRequest> findByDeliveryPersonIdAndStatusOrderByDeliveryIdDesc(
            Integer deliveryPersonId, String status);

    List<DeliveryRequest> findByStatusOrderByDeliveryIdAsc(String status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from DeliveryRequest d where d.deliveryId = :deliveryId")
    Optional<DeliveryRequest> findForUpdateById(@Param("deliveryId") Integer deliveryId);

    long countByStatus(String status);
}
