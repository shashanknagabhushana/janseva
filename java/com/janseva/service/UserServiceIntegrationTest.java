package com.janseva.service;

import com.janseva.dto.UserDTO;
import com.janseva.entity.Role;
import com.janseva.entity.User;
import com.janseva.entity.UserStatus;
import com.janseva.event.AccountStatusEvent;
import com.janseva.exception.BusinessException;
import com.janseva.repository.BeneficiaryRepository;
import com.janseva.repository.FpsDealerRepository;
import com.janseva.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies plain-text account password storage and administrator approval workflow.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
@RecordApplicationEvents
class UserServiceIntegrationTest {

    @Autowired private UserService userService;
    @Autowired private UserRepository userRepository;
    @Autowired private BeneficiaryRepository beneficiaryRepository;
    @Autowired private FpsDealerRepository fpsDealerRepository;
    @Autowired private ApplicationEvents events;

    @Test
    void registrationCreatesPendingBeneficiaryWithPlainTextPasswordAndProfile() {
        User user = userService.register(dto("Asha Devi", "Asha.Devi@example.test", "Secret@123", "BENEFICIARY"));

        assertNotNull(user.getUserId());
        assertEquals(UserStatus.PENDING, user.getStatus());
        assertEquals(Role.BENEFICIARY, user.getRole());
        assertEquals("asha.devi@example.test", user.getEmail());
        assertEquals("Secret@123", user.getPassword());
        assertTrue(beneficiaryRepository.findFirstByUserId(user.getUserId()).isPresent());
    }

    @Test
    void registrationCreatesFpsDealerProfile() {
        User user = userService.register(dto("Ravi Kumar", "ravi.fps@example.test", "Secret@123", "FPS"));

        assertEquals(Role.FPS, user.getRole());
        assertTrue(fpsDealerRepository.findFirstByUserId(user.getUserId()).isPresent());
    }

    @Test
    void duplicateEmailIsRejectedCaseInsensitively() {
        userService.register(dto("Asha Devi", "asha@example.test", "Secret@123", "BENEFICIARY"));

        BusinessException error = assertThrows(BusinessException.class, () ->
                userService.register(dto("Asha Two", "ASHA@EXAMPLE.TEST", "Secret@123", "BENEFICIARY")));
        assertTrue(error.getMessage().contains("already exists"));
    }

    @Test
    void administratorCannotSelfRegister() {
        BusinessException error = assertThrows(BusinessException.class, () ->
                userService.register(dto("Fake Admin", "fake.admin@example.test", "Secret@123", "ADMIN")));
        assertTrue(error.getMessage().contains("cannot be self-registered"));
    }

    @Test
    void unknownRoleIsRejected() {
        assertThrows(BusinessException.class, () ->
                userService.register(dto("Unknown Role", "unknown@example.test", "Secret@123", "SUPERUSER")));
    }

    @Test
    void pendingAccountCannotAuthenticate() {
        userService.register(dto("Asha Devi", "asha@example.test", "Secret@123", "BENEFICIARY"));

        BusinessException error = assertThrows(BusinessException.class, () ->
                userService.authenticate("asha@example.test", "Secret@123", Role.BENEFICIARY));
        assertTrue(error.getMessage().contains("awaiting administrator approval"));
    }

    @Test
    void rejectedAccountCannotAuthenticate() {
        User user = userService.register(dto("Ravi Kumar", "ravi.fps@example.test", "Secret@123", "FPS"));
        userService.rejectUser(user.getEmail());

        BusinessException error = assertThrows(BusinessException.class, () ->
                userService.authenticate("ravi.fps@example.test", "Secret@123", Role.FPS));
        assertTrue(error.getMessage().contains("rejected"));
    }

    @Test
    void wrongPasswordIsRejected() {
        User user = userService.register(dto("Asha Devi", "asha@example.test", "Secret@123", "BENEFICIARY"));
        userService.approveUser(user.getEmail());

        BusinessException error = assertThrows(BusinessException.class, () ->
                userService.authenticate("asha@example.test", "Wrong@123", Role.BENEFICIARY));
        assertTrue(error.getMessage().contains("Invalid credentials"));
    }

    @Test
    void accountIsScopedToItsRole() {
        User user = userService.register(dto("Asha Devi", "asha@example.test", "Secret@123", "BENEFICIARY"));
        userService.approveUser(user.getEmail());

        assertThrows(BusinessException.class, () ->
                userService.authenticate("asha@example.test", "Secret@123", Role.FPS));
    }

    @Test
    void plainTextPasswordRemainsPlainTextAfterSuccessfulLogin() {
        User user = userService.register(dto("Asha Devi", "asha@example.test", "Secret@123", "BENEFICIARY"));
        user.setStatus(UserStatus.APPROVED);
        user.setPassword("legacyPass1");
        userRepository.save(user);

        User authenticated = userService.authenticate("asha@example.test", "legacyPass1", Role.BENEFICIARY);

        assertEquals(user.getUserId(), authenticated.getUserId());
        String stored = userRepository.findById(user.getUserId())
                .orElseThrow(AssertionError::new).getPassword();
        assertEquals("legacyPass1", stored);
    }

    @Test
    void approvingFpsAccountPublishesStatusEvent() {
        User user = userService.register(dto("Ravi Kumar", "ravi.fps@example.test", "Secret@123", "FPS"));
        assertEquals(UserStatus.PENDING, user.getStatus());

        userService.approveUser(user.getEmail());

        assertEquals(UserStatus.APPROVED, userRepository.findById(user.getUserId())
                .orElseThrow(AssertionError::new).getStatus());
        assertEquals(1, events.stream(AccountStatusEvent.class).count());
    }

    @Test
    void beneficiaryRemainsPendingUntilAdministratorApprovalAndCanBeRejected() {
        User user = userService.register(dto("Asha Devi", "asha@example.test", "Secret@123", "BENEFICIARY"));
        assertEquals(UserStatus.PENDING, user.getStatus());

        userService.rejectUser(user.getEmail());
        assertEquals(UserStatus.REJECTED, userRepository.findById(user.getUserId())
                .orElseThrow(AssertionError::new).getStatus());
    }

    @Test
    void pendingListsReturnOnlyMatchingRole() {
        userService.register(dto("Ravi Kumar", "ravi.fps@example.test", "Secret@123", "FPS"));
        userService.register(dto("Asha Devi", "asha@example.test", "Secret@123", "BENEFICIARY"));

        assertEquals(1, userService.pendingUsers(Role.FPS).size());
        assertEquals(1, userService.pendingUsers(Role.BENEFICIARY).size());
        assertEquals("ravi.fps@example.test", userService.pendingUsers(Role.FPS).get(0).getEmail());
    }

    private UserDTO dto(String name, String email, String password, String role) {
        UserDTO dto = new UserDTO();
        dto.setFullName(name);
        dto.setEmail(email);
        dto.setMobile("9876543210");
        dto.setPassword(password);
        dto.setRole(role);
        return dto;
    }
}
