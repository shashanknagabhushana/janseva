package com.janseva.service;

import com.janseva.config.OtpProperties;
import com.janseva.entity.OtpVerification;
import com.janseva.event.OtpRequestedEvent;
import com.janseva.repository.OtpVerificationRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;

@Service
public class OtpService {

    public enum Result {
        SUCCESS,
        INVALID,
        EXPIRED,
        LOCKED,
        NOT_FOUND,
        TOO_SOON,
        RESEND_LIMIT
    }

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String PURPOSE_REGISTRATION = "REGISTRATION";
    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_VERIFIED = "VERIFIED";
    private static final String STATUS_EXPIRED = "EXPIRED";
    private static final String STATUS_LOCKED = "LOCKED";

    private final OtpVerificationRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final OtpProperties properties;
    private final ApplicationEventPublisher eventPublisher;

    public OtpService(OtpVerificationRepository repository,
                      PasswordEncoder passwordEncoder,
                      OtpProperties properties,
                      ApplicationEventPublisher eventPublisher) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.properties = properties;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void issueRegistrationOtp(String email) {
        String normalized = normalize(email);
        repository.expirePending(normalized, PURPOSE_REGISTRATION, STATUS_EXPIRED);
        String otp = generateOtp(properties.getLength());
        LocalDateTime now = LocalDateTime.now();

        OtpVerification entity = new OtpVerification();
        entity.setEmail(normalized);
        entity.setOtpHash(passwordEncoder.encode(otp));
        entity.setCreatedTime(now);
        entity.setExpiresTime(now.plusMinutes(properties.getExpiryMinutes()));
        entity.setAttempts(0);
        entity.setStatus(STATUS_PENDING);
        entity.setPurpose(PURPOSE_REGISTRATION);
        repository.save(entity);

        eventPublisher.publishEvent(new OtpRequestedEvent(normalized, otp, "beneficiary registration"));
    }

    @Transactional
    public Result resendRegistrationOtp(String email) {
        String normalized = normalize(email);
        Optional<OtpVerification> latest = repository
                .findFirstByEmailIgnoreCaseAndPurposeAndStatusOrderByOtpIdDesc(
                        normalized, PURPOSE_REGISTRATION, STATUS_PENDING);

        LocalDateTime now = LocalDateTime.now();
        if (latest.isPresent()) {
            LocalDateTime created = latest.get().getCreatedTime();
            if (created != null && created.plusSeconds(properties.getResendCooldownSeconds()).isAfter(now)) {
                return Result.TOO_SOON;
            }
        }

        long sentInLastDay = repository.countByEmailIgnoreCaseAndPurposeAndCreatedTimeAfter(
                normalized, PURPOSE_REGISTRATION, now.minusHours(24));
        if (sentInLastDay > properties.getMaxResends()) {
            return Result.RESEND_LIMIT;
        }

        issueRegistrationOtp(normalized);
        return Result.SUCCESS;
    }

    @Transactional
    public Result verifyRegistrationOtp(String email, String code) {
        if (code == null || code.trim().isEmpty()) {
            return Result.INVALID;
        }
        String normalized = normalize(email);
        Optional<OtpVerification> optional = repository
                .findFirstByEmailIgnoreCaseAndPurposeAndStatusOrderByOtpIdDesc(
                        normalized, PURPOSE_REGISTRATION, STATUS_PENDING);
        if (!optional.isPresent()) {
            // Report the terminal state of the most recent code instead of a
            // generic "not found" once an OTP is locked or has expired.
            Optional<OtpVerification> latest =
                    repository.findFirstByEmailIgnoreCaseOrderByOtpIdDesc(normalized);
            if (latest.isPresent()) {
                String status = latest.get().getStatus();
                if (STATUS_LOCKED.equals(status)) {
                    return Result.LOCKED;
                }
                if (STATUS_EXPIRED.equals(status)) {
                    return Result.EXPIRED;
                }
            }
            return Result.NOT_FOUND;
        }

        OtpVerification otp = optional.get();
        LocalDateTime now = LocalDateTime.now();
        if (otp.getExpiresTime() == null || otp.getExpiresTime().isBefore(now)) {
            otp.setStatus(STATUS_EXPIRED);
            repository.save(otp);
            return Result.EXPIRED;
        }

        int attempts = otp.getAttempts() == null ? 0 : otp.getAttempts();
        if (attempts >= properties.getMaxAttempts()) {
            otp.setStatus(STATUS_LOCKED);
            repository.save(otp);
            return Result.LOCKED;
        }

        otp.setAttempts(attempts + 1);
        if (passwordEncoder.matches(code.trim(), otp.getOtpHash())) {
            otp.setStatus(STATUS_VERIFIED);
            repository.save(otp);
            return Result.SUCCESS;
        }

        if (otp.getAttempts() >= properties.getMaxAttempts()) {
            otp.setStatus(STATUS_LOCKED);
        }
        repository.save(otp);
        return Result.INVALID;
    }

    private String generateOtp(int length) {
        StringBuilder builder = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            builder.append(RANDOM.nextInt(10));
        }
        return builder.toString();
    }

    private String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
