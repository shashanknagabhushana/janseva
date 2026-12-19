package com.janseva.service;

import com.janseva.config.OtpProperties;
import com.janseva.entity.OtpVerification;
import com.janseva.event.OtpRequestedEvent;
import com.janseva.repository.OtpVerificationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies the OTP policy: BCrypt-at-rest storage, expiry, attempt limits,
 * resend cooldown and the daily resend cap.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
@RecordApplicationEvents
class OtpServiceIntegrationTest {

    private static final String EMAIL = "otp.citizen@example.test";
    private static final String PURPOSE = "REGISTRATION";

    @Autowired private OtpService otpService;
    @Autowired private OtpVerificationRepository repository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private OtpProperties properties;
    @Autowired private ApplicationEvents events;

    @Test
    void issuedOtpIsHashedAndNeverStoredInPlainText() {
        otpService.issueRegistrationOtp(EMAIL);

        OtpVerification stored = latest();
        assertEquals("PENDING", stored.getStatus());
        assertEquals(EMAIL, stored.getEmail());
        assertNotEquals(rawOtp(), stored.getOtpHash());
        assertTrue(stored.getOtpHash().startsWith("$2"));
        assertTrue(passwordEncoder.matches(rawOtp(), stored.getOtpHash()));
        assertNotNull(stored.getExpiresTime());
        assertTrue(stored.getExpiresTime().isAfter(LocalDateTime.now()));
    }

    @Test
    void correctOtpIsAcceptedOnce() {
        otpService.issueRegistrationOtp(EMAIL);
        String code = rawOtp();

        assertEquals(OtpService.Result.SUCCESS, otpService.verifyRegistrationOtp(EMAIL, code));
        assertEquals("VERIFIED", latest().getStatus());
        assertEquals(OtpService.Result.NOT_FOUND, otpService.verifyRegistrationOtp(EMAIL, code));
    }

    @Test
    void expiredOtpIsRejectedAndMarkedExpired() {
        otpService.issueRegistrationOtp(EMAIL);
        String code = rawOtp();

        OtpVerification stored = latest();
        stored.setExpiresTime(LocalDateTime.now().minusMinutes(1));
        repository.save(stored);

        assertEquals(OtpService.Result.EXPIRED, otpService.verifyRegistrationOtp(EMAIL, code));
        assertEquals("EXPIRED", latest().getStatus());
    }

    @Test
    void otpLocksAfterConfiguredNumberOfWrongAttempts() {
        otpService.issueRegistrationOtp(EMAIL);

        for (int attempt = 1; attempt < properties.getMaxAttempts(); attempt++) {
            assertEquals(OtpService.Result.INVALID, otpService.verifyRegistrationOtp(EMAIL, "000000"));
        }
        assertEquals(OtpService.Result.INVALID, otpService.verifyRegistrationOtp(EMAIL, "000000"));
        assertEquals("LOCKED", latest().getStatus());

        // Even the correct code cannot be used once the record is locked.
        assertEquals(OtpService.Result.LOCKED, otpService.verifyRegistrationOtp(EMAIL, rawOtp()));
    }

    @Test
    void resendWithinCooldownIsRejected() {
        otpService.issueRegistrationOtp(EMAIL);
        assertEquals(OtpService.Result.TOO_SOON, otpService.resendRegistrationOtp(EMAIL));
        assertEquals(1, countOtpEvents());
    }

    @Test
    void resendAfterCooldownIssuesFreshCode() {
        otpService.issueRegistrationOtp(EMAIL);
        OtpVerification first = latest();
        first.setCreatedTime(LocalDateTime.now().minusMinutes(2));
        repository.save(first);

        assertEquals(OtpService.Result.SUCCESS, otpService.resendRegistrationOtp(EMAIL));
        assertEquals(2, countOtpEvents());
        assertEquals("EXPIRED", repository.findById(first.getOtpId()).orElseThrow(AssertionError::new).getStatus());

        OtpVerification pending = latest();
        assertEquals("PENDING", pending.getStatus());
        assertNotEquals(first.getOtpId(), pending.getOtpId());
    }

    @Test
    void resendCapIsEnforced() {
        LocalDateTime created = LocalDateTime.now().minusMinutes(30);
        for (int i = 0; i <= properties.getMaxResends(); i++) {
            OtpVerification row = new OtpVerification();
            row.setEmail(EMAIL);
            row.setOtpHash(passwordEncoder.encode("123456"));
            row.setCreatedTime(created);
            row.setExpiresTime(created.plusMinutes(properties.getExpiryMinutes()));
            row.setAttempts(0);
            row.setStatus("EXPIRED");
            row.setPurpose(PURPOSE);
            repository.save(row);
        }

        assertEquals(OtpService.Result.RESEND_LIMIT, otpService.resendRegistrationOtp(EMAIL));
    }

    @Test
    void verifyWithoutActiveOtpReturnsNotFound() {
        assertEquals(OtpService.Result.NOT_FOUND,
                otpService.verifyRegistrationOtp("nobody@example.test", "123456"));
    }

    @Test
    void blankOtpIsInvalid() {
        otpService.issueRegistrationOtp(EMAIL);
        assertEquals(OtpService.Result.INVALID, otpService.verifyRegistrationOtp(EMAIL, "  "));
        assertFalse(rawOtp().isEmpty());
    }

    private OtpVerification latest() {
        Optional<OtpVerification> latest = repository.findFirstByEmailIgnoreCaseOrderByOtpIdDesc(EMAIL);
        return latest.orElseThrow(() -> new AssertionError("No OTP record was persisted"));
    }

    private String rawOtp() {
        List<OtpRequestedEvent> captured = events.stream(OtpRequestedEvent.class)
                .collect(java.util.stream.Collectors.toList());
        assertFalse(captured.isEmpty(), "No OTP event was published");
        return captured.get(captured.size() - 1).getOtp();
    }

    private long countOtpEvents() {
        return events.stream(OtpRequestedEvent.class).count();
    }
}
