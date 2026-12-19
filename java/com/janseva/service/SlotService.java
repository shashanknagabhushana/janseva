package com.janseva.service;

import com.janseva.dto.SlotBookingDTO;
import com.janseva.dto.UserDTO;
import com.janseva.entity.Role;
import com.janseva.entity.SlotBooking;
import com.janseva.entity.User;
import com.janseva.entity.UserStatus;
import com.janseva.exception.BusinessException;
import com.janseva.repository.SlotBookingRepository;
import com.janseva.util.Dates;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class SlotService {

    private static final Set<String> ALLOWED_SLOTS = new LinkedHashSet<String>(Arrays.asList(
            "09:00 - 11:00",
            "11:00 - 13:00",
            "14:00 - 16:00",
            "16:00 - 18:00"));

    private final SlotBookingRepository repository;
    private final UserService userService;
    private final BeneficiaryService beneficiaryService;
    private final RationCardService rationCardService;

    public SlotService(SlotBookingRepository repository,
                       UserService userService,
                       BeneficiaryService beneficiaryService,
                       RationCardService rationCardService) {
        this.repository = repository;
        this.userService = userService;
        this.beneficiaryService = beneficiaryService;
        this.rationCardService = rationCardService;
    }

    @Transactional
    public SlotBooking book(Integer beneficiaryId, Integer fpsUserId,
                            LocalDate bookingDate, String timeSlot) {
        if (bookingDate == null) {
            throw new BusinessException("Please choose a booking date.");
        }
        if (!bookingDate.isAfter(LocalDate.now())) {
            throw new BusinessException("Booking date must be greater than today.");
        }
        if (timeSlot == null || !ALLOWED_SLOTS.contains(timeSlot.trim())) {
            throw new BusinessException("Please choose a valid time slot.");
        }
        User fps = userService.requireById(fpsUserId);
        if (fps.getRole() != Role.FPS || fps.getStatus() != UserStatus.APPROVED) {
            throw new BusinessException("The selected fair price shop is not available.");
        }
        boolean duplicate = repository.existsByBeneficiaryIdAndBookingDateAndTimeSlotAndStatusNot(
                beneficiaryId, bookingDate, timeSlot.trim(), "REJECTED");
        if (duplicate) {
            throw new BusinessException("You already have a booking for this date and time slot.");
        }

        SlotBooking booking = new SlotBooking();
        booking.setBeneficiaryId(beneficiaryId);
        booking.setFpsUserId(fpsUserId);
        booking.setBookingDate(bookingDate);
        booking.setTimeSlot(timeSlot.trim());
        booking.setStatus("PENDING");
        booking.setCreatedDate(java.time.LocalDateTime.now());
        return repository.save(booking);
    }

    @Transactional(readOnly = true)
    public SlotBookingDTO latest(Integer beneficiaryId) {
        return repository.findFirstByBeneficiaryIdOrderByBookingIdDesc(beneficiaryId)
                .map(this::toDto).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<SlotBookingDTO> forFps(Integer fpsUserId) {
        List<SlotBookingDTO> result = new ArrayList<SlotBookingDTO>();
        for (SlotBooking booking : repository.findByFpsUserIdOrderByBookingDateAsc(fpsUserId)) {
            result.add(toDto(booking));
        }
        return result;
    }

    @Transactional
    public void approve(Integer bookingId, Integer fpsUserId) {
        SlotBooking booking = require(bookingId);
        if (!booking.getFpsUserId().equals(fpsUserId)) {
            throw new BusinessException("This booking does not belong to your fair price shop.");
        }
        if (!"PENDING".equals(booking.getStatus())) {
            throw new BusinessException("This booking has already been reviewed.");
        }
        booking.setStatus("APPROVED");
        repository.save(booking);
    }

    @Transactional
    public void reject(Integer bookingId, Integer fpsUserId) {
        SlotBooking booking = require(bookingId);
        if (!booking.getFpsUserId().equals(fpsUserId)) {
            throw new BusinessException("This booking does not belong to your fair price shop.");
        }
        if (!"PENDING".equals(booking.getStatus())) {
            throw new BusinessException("This booking has already been reviewed.");
        }
        booking.setStatus("REJECTED");
        repository.save(booking);
    }

    @Transactional(readOnly = true)
    public List<UserDTO> fpsOptions() {
        List<UserDTO> result = new ArrayList<UserDTO>();
        for (User user : userService.approvedUsers(Role.FPS)) {
            UserDTO dto = new UserDTO();
            dto.setUserId(user.getUserId());
            dto.setFullName(user.getFullName());
            result.add(dto);
        }
        return result;
    }

    public List<String> allowedSlots() {
        return new ArrayList<String>(ALLOWED_SLOTS);
    }

    private SlotBooking require(Integer bookingId) {
        return repository.findById(bookingId)
                .orElseThrow(() -> new BusinessException("Slot booking not found."));
    }

    public SlotBookingDTO toDto(SlotBooking entity) {
        SlotBookingDTO dto = new SlotBookingDTO();
        dto.setBookingId(entity.getBookingId());
        dto.setBeneficiaryId(entity.getBeneficiaryId());
        dto.setFpsUserId(entity.getFpsUserId());
        dto.setBookingDate(Dates.date(entity.getBookingDate()));
        dto.setTimeSlot(entity.getTimeSlot());
        dto.setStatus(entity.getStatus());
        dto.setBeneficiaryName(beneficiaryService.beneficiaryName(entity.getBeneficiaryId()));
        dto.setFpsName(userService.displayName(entity.getFpsUserId()));
        com.janseva.dto.RationCardDTO card = rationCardService.status(entity.getBeneficiaryId());
        dto.setRationCardNo(card == null || card.getRationCardNo() == null
                ? "-" : card.getRationCardNo());
        return dto;
    }
}
