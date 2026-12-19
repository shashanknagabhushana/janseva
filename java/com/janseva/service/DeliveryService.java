package com.janseva.service;

import com.janseva.config.OtpProperties;
import com.janseva.dto.DeliveryDTO;
import com.janseva.dto.UserDTO;
import com.janseva.entity.Beneficiary;
import com.janseva.entity.DeliveryRequest;
import com.janseva.entity.Role;
import com.janseva.entity.User;
import com.janseva.entity.UserStatus;
import com.janseva.event.DeliveryCompletedEvent;
import com.janseva.exception.BusinessException;
import com.janseva.repository.BeneficiaryRepository;
import com.janseva.repository.DeliveryRequestRepository;
import com.janseva.repository.UserRepository;
import com.janseva.util.Dates;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class DeliveryService {

    private final DeliveryRequestRepository repository;
    private final UserRepository userRepository;
    private final BeneficiaryRepository beneficiaryRepository;
    private final UserService userService;
    private final ApplicationEventPublisher eventPublisher;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final OtpProperties otpProperties;
    private final SecureRandom secureRandom = new SecureRandom();

    public DeliveryService(DeliveryRequestRepository repository,
                           UserRepository userRepository,
                           BeneficiaryRepository beneficiaryRepository,
                           UserService userService,
                           ApplicationEventPublisher eventPublisher,
                           EmailService emailService,
                           PasswordEncoder passwordEncoder,
                           OtpProperties otpProperties) {
        this.repository = repository;
        this.userRepository = userRepository;
        this.beneficiaryRepository = beneficiaryRepository;
        this.userService = userService;
        this.eventPublisher = eventPublisher;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
        this.otpProperties = otpProperties;
    }

    @Transactional(readOnly = true)
    public List<DeliveryDTO> allRequests() {
        List<DeliveryDTO> result = new ArrayList<DeliveryDTO>();
        for (DeliveryRequest request : repository.findAllByOrderByDeliveryIdDesc()) {
            result.add(toDto(request));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<DeliveryDTO> assignedFor(Integer deliveryPersonId) {
        List<DeliveryDTO> result = new ArrayList<DeliveryDTO>();
        for (DeliveryRequest request : repository
                .findByDeliveryPersonIdOrderByDeliveryIdDesc(deliveryPersonId)) {
            result.add(toDto(request));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<DeliveryDTO> historyFor(Integer deliveryPersonId) {
        List<DeliveryDTO> result = new ArrayList<DeliveryDTO>();
        for (DeliveryRequest request : repository
                .findByDeliveryPersonIdAndStatusOrderByDeliveryIdDesc(deliveryPersonId, "DELIVERED")) {
            result.add(toDto(request));
        }
        return result;
    }

    @Transactional
    public void assign(Integer deliveryId, Integer deliveryPersonId) {
        DeliveryRequest request = repository.findForUpdateById(deliveryId)
                .orElseThrow(() -> new BusinessException("Delivery request not found."));
        if (!"PENDING".equals(request.getStatus())) {
            throw new BusinessException("Only pending delivery requests can be assigned.");
        }
        User deliveryPerson = userService.requireById(deliveryPersonId);
        if (deliveryPerson.getRole() != Role.DELIVERY
                || deliveryPerson.getStatus() != UserStatus.APPROVED) {
            throw new BusinessException("The selected delivery agent is not approved.");
        }
        request.setDeliveryPersonId(deliveryPersonId);
        request.setStatus("ASSIGNED");
        request.setAssignedDate(LocalDateTime.now());
        repository.save(request);
    }

    /**
     * Generates and emails an OTP. This method never marks the delivery as delivered.
     */
    @Transactional
    public String requestDeliveryOtp(Integer deliveryId, Integer deliveryPersonId) {
        DeliveryRequest request = repository.findForUpdateById(deliveryId)
                .orElseThrow(() -> new BusinessException("Delivery request not found."));

        requireAssignedPartner(request, deliveryPersonId);

        if (!"ASSIGNED".equals(request.getStatus())
                && !"DELIVERY_ATTEMPTED".equals(request.getStatus())
                && !"DELIVERY_CONFIRMATION_PENDING".equals(request.getStatus())) {
            throw new BusinessException("OTP can only be requested for an active assigned delivery.");
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime windowStart = request.getDeliveryOtpWindowStartedAt();
        if (windowStart == null || windowStart.isBefore(now.minusHours(24))) {
            request.setDeliveryOtpWindowStartedAt(now);
            request.setDeliveryOtpRequestCount(0);
        }

        if (request.getDeliveryOtpSentAt() != null
                && request.getDeliveryOtpSentAt().isAfter(
                    now.minusSeconds(otpProperties.getResendCooldownSeconds()))) {
            throw new BusinessException("Please wait before requesting another OTP.");
        }

        if (request.getDeliveryOtpRequestCount() >= otpProperties.getMaxResends()) {
            throw new BusinessException("Maximum delivery OTP requests reached. Try again after 24 hours.");
        }

        Beneficiary beneficiary = beneficiaryRepository.findById(request.getBeneficiaryId())
                .orElseThrow(() -> new BusinessException("Beneficiary record not found."));
        User user = userRepository.findById(beneficiary.getUserId())
                .orElseThrow(() -> new BusinessException("Beneficiary account not found."));
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            throw new BusinessException("Beneficiary does not have a registered email address.");
        }

        int otpNumber = 100000 + secureRandom.nextInt(900000);
        String otp = String.valueOf(otpNumber);

        try {
            emailService.sendDeliveryOtp(user.getEmail(), user.getFullName(),
                    request.getRationCardNo(), otp, otpProperties.getExpiryMinutes());
        } catch (IllegalStateException ex) {
            throw new BusinessException(ex.getMessage(), ex);
        }

        request.setDeliveryOtpHash(passwordEncoder.encode(otp));
        request.setDeliveryOtpExpiresAt(now.plusMinutes(otpProperties.getExpiryMinutes()));
        request.setDeliveryOtpSentAt(now);
        request.setDeliveryOtpAttempts(0);
        request.setDeliveryOtpRequestCount(request.getDeliveryOtpRequestCount() + 1);
        request.setStatus("DELIVERY_CONFIRMATION_PENDING");
        repository.save(request);

        return com.janseva.util.Masking.email(user.getEmail());
    }

    /**
     * Returns true only when the beneficiary OTP is correct and delivery is completed.
     * Invalid attempts are persisted instead of being rolled back.
     */
    @Transactional
    public boolean verifyDeliveryOtp(Integer deliveryId, Integer deliveryPersonId, String suppliedOtp) {
        DeliveryRequest request = repository.findForUpdateById(deliveryId)
                .orElseThrow(() -> new BusinessException("Delivery request not found."));
        requireAssignedPartner(request, deliveryPersonId);

        if (!"DELIVERY_CONFIRMATION_PENDING".equals(request.getStatus())) {
            throw new BusinessException("Request a delivery OTP before verifying it.");
        }

        if (request.getDeliveryOtpHash() == null || request.getDeliveryOtpExpiresAt() == null) {
            throw new BusinessException("No active delivery OTP. Request a new OTP.");
        }

        LocalDateTime now = LocalDateTime.now();
        if (now.isAfter(request.getDeliveryOtpExpiresAt())) {
            request.setDeliveryOtpHash(null);
            request.setDeliveryOtpExpiresAt(null);
            repository.save(request);
            return false;
        }

        if (request.getDeliveryOtpAttempts() >= otpProperties.getMaxAttempts()) {
            request.setDeliveryOtpHash(null);
            request.setDeliveryOtpExpiresAt(null);
            repository.save(request);
            return false;
        }

        String normalizedOtp = suppliedOtp == null ? "" : suppliedOtp.trim();
        if (!normalizedOtp.matches("\\d{6}")
                || !passwordEncoder.matches(normalizedOtp, request.getDeliveryOtpHash())) {
            int attempts = request.getDeliveryOtpAttempts() + 1;
            request.setDeliveryOtpAttempts(attempts);
            if (attempts >= otpProperties.getMaxAttempts()) {
                request.setDeliveryOtpHash(null);
                request.setDeliveryOtpExpiresAt(null);
            }
            repository.save(request);
            return false;
        }

        request.setStatus("DELIVERED");
        request.setDeliveredDate(now);
        request.setDeliveryOtpHash(null);
        request.setDeliveryOtpExpiresAt(null);
        request.setDeliveryOtpAttempts(0);
        repository.save(request);

        Beneficiary beneficiary = beneficiaryRepository.findById(request.getBeneficiaryId()).orElse(null);
        User user = beneficiary == null ? null
                : userRepository.findById(beneficiary.getUserId()).orElse(null);
        if (user != null) {
            eventPublisher.publishEvent(new DeliveryCompletedEvent(
                    user.getEmail(), user.getFullName(), request.getRationCardNo()));
        }
        return true;
    }

    @Transactional
    public void recordDeliveryAttempt(Integer deliveryId, Integer deliveryPersonId, String reason) {
        DeliveryRequest request = repository.findForUpdateById(deliveryId)
                .orElseThrow(() -> new BusinessException("Delivery request not found."));
        requireAssignedPartner(request, deliveryPersonId);

        if (!"ASSIGNED".equals(request.getStatus())
                && !"DELIVERY_CONFIRMATION_PENDING".equals(request.getStatus())
                && !"DELIVERY_ATTEMPTED".equals(request.getStatus())) {
            throw new BusinessException("A delivery attempt cannot be recorded for this order.");
        }

        if (reason == null || reason.trim().isEmpty()) {
            throw new BusinessException("Please enter the reason for the unsuccessful delivery.");
        }

        request.setStatus("DELIVERY_ATTEMPTED");
        request.setDeliveryAttemptReason(reason.trim().length() > 500
                ? reason.trim().substring(0, 500) : reason.trim());
        request.setDeliveryAttemptedDate(LocalDateTime.now());
        request.setDeliveryOtpHash(null);
        request.setDeliveryOtpExpiresAt(null);
        request.setDeliveryOtpAttempts(0);
        repository.save(request);
    }

    private void requireAssignedPartner(DeliveryRequest request, Integer deliveryPersonId) {
        if (deliveryPersonId == null || !deliveryPersonId.equals(request.getDeliveryPersonId())) {
            throw new BusinessException("This delivery is not assigned to you.");
        }
    }

    @Transactional(readOnly = true)
    public List<UserDTO> deliveryPersons() {
        List<UserDTO> result = new ArrayList<UserDTO>();
        for (User user : userService.approvedUsers(Role.DELIVERY)) {
            UserDTO dto = new UserDTO();
            dto.setUserId(user.getUserId());
            dto.setFullName(user.getFullName());
            dto.setMobile(user.getMobile());
            result.add(dto);
        }
        return result;
    }

    @Transactional(readOnly = true)
    public long pendingCount() {
        return repository.countByStatus("PENDING");
    }

    @Transactional(readOnly = true)
    public long assignedCount() {
        return repository.countByStatus("ASSIGNED")
                + repository.countByStatus("DELIVERY_CONFIRMATION_PENDING")
                + repository.countByStatus("DELIVERY_ATTEMPTED");
    }

    @Transactional(readOnly = true)
    public long deliveredCount() {
        return repository.countByStatus("DELIVERED");
    }

    public DeliveryDTO toDto(DeliveryRequest entity) {
        DeliveryDTO dto = new DeliveryDTO();
        dto.setDeliveryId(entity.getDeliveryId());
        dto.setBeneficiaryId(entity.getBeneficiaryId());
        dto.setRationCardNo(entity.getRationCardNo());
        dto.setDeliveryAddress(entity.getDeliveryAddress());
        dto.setMobile(entity.getMobile());
        dto.setRiceQty(entity.getRiceQty());
        dto.setWheatQty(entity.getWheatQty());
        dto.setSugarQty(entity.getSugarQty());
        dto.setKeroseneQty(entity.getKeroseneQty());
        dto.setStatus(entity.getStatus());
        dto.setDeliveryPersonId(entity.getDeliveryPersonId());
        dto.setRequestDate(Dates.dateTime(entity.getRequestDate()));
        dto.setAssignedDate(Dates.dateTime(entity.getAssignedDate()));
        dto.setDeliveredDate(Dates.dateTime(entity.getDeliveredDate()));
        dto.setDeliveryAttemptReason(entity.getDeliveryAttemptReason());
        dto.setDeliveryAttemptedDate(Dates.dateTime(entity.getDeliveryAttemptedDate()));
        dto.setBeneficiaryName(beneficiaryName(entity.getBeneficiaryId()));
        dto.setDeliveryPersonName(entity.getDeliveryPersonId() == null
                ? "Not assigned" : userService.displayName(entity.getDeliveryPersonId()));
        return dto;
    }

    private String beneficiaryName(Integer beneficiaryId) {
        if (beneficiaryId == null) {
            return "Unknown beneficiary";
        }
        Beneficiary beneficiary = beneficiaryRepository.findById(beneficiaryId).orElse(null);
        if (beneficiary == null) {
            return "Unknown beneficiary";
        }
        return userRepository.findById(beneficiary.getUserId())
                .map(User::getFullName).orElse("Unknown beneficiary");
    }
}
