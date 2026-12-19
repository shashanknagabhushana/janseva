package com.janseva.repository;

import com.janseva.entity.SlotBooking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SlotBookingRepository extends JpaRepository<SlotBooking, Integer> {

    List<SlotBooking> findByFpsUserIdOrderByBookingDateAsc(Integer fpsUserId);

    Optional<SlotBooking> findFirstByBeneficiaryIdOrderByBookingIdDesc(Integer beneficiaryId);

    boolean existsByBeneficiaryIdAndBookingDateAndTimeSlotAndStatusNot(
            Integer beneficiaryId, LocalDate bookingDate, String timeSlot, String status);

    long countByFpsUserIdAndStatus(Integer fpsUserId, String status);
}
