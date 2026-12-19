package com.janseva.web;

import com.janseva.config.AdminProperties;
import com.janseva.dto.UserDTO;
import com.janseva.entity.AadhaarVerification;
import com.janseva.entity.Beneficiary;
import com.janseva.entity.Role;
import com.janseva.entity.User;
import com.janseva.entity.VerificationStatus;
import com.janseva.repository.AadhaarVerificationRepository;
import com.janseva.repository.BeneficiaryRepository;
import com.janseva.repository.UserRepository;
import com.janseva.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Verifies the central interceptor: anonymous users are redirected to the
 * correct login page, authenticated users cannot cross role boundaries, the
 * session is populated at login and invalidated at logout, and document
 * downloads are restricted to the owner, an FPS dealer or the administrator.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class WebSecurityIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserService userService;
    @Autowired private UserRepository userRepository;
    @Autowired private BeneficiaryRepository beneficiaryRepository;
    @Autowired private AadhaarVerificationRepository aadhaarRepository;
    @Autowired private AdminProperties adminProperties;

    @Test
    void anonymousUsersAreRedirectedToRoleSpecificLogin() throws Exception {
        mockMvc.perform(get("/beneficiary/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/login*"));
        mockMvc.perform(get("/fps/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/fps/login*"));
        mockMvc.perform(get("/delivery/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/delivery/login*"));
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/admin/login*"));
    }

    @Test
    void anonymousDocumentRequestIsRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/files/aadhaar/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/login*"));
    }

    @Test
    void authenticatedUserCannotCrossRoleBoundaries() throws Exception {
        mockMvc.perform(get("/beneficiary/dashboard").session(fpsSession()))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/fps/dashboard").session(deliverySession()))
                .andExpect(status().isForbidden());
        // Admin pages always send non-administrators to the administrator login.
        mockMvc.perform(get("/admin/dashboard").session(beneficiarySession()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/admin/login*"));
        mockMvc.perform(get("/delivery/dashboard").session(beneficiarySession()))
                .andExpect(status().isForbidden());
    }

    @Test
    void beneficiaryCanReachOwnDashboardAndLegacyAlias() throws Exception {
        mockMvc.perform(get("/beneficiary/dashboard").session(beneficiarySession()))
                .andExpect(status().isOk())
                .andExpect(view().name("beneficiary_dashboard"));

        mockMvc.perform(get("/beneficiary_dashboard.jsp").session(beneficiarySession()))
                .andExpect(status().isOk())
                .andExpect(view().name("beneficiary_dashboard"));
    }

    @Test
    void administratorLoginStoresAdminSessionAttribute() throws Exception {
        MockHttpSession session = new MockHttpSession();

        mockMvc.perform(post("/admin/login")
                        .session(session)
                        .param("email", adminProperties.getEmail())
                        .param("password", adminProperties.getPassword()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/admin/dashboard*"));

        assertNotNull(session.getAttribute(SessionSupport.ADMIN));
        assertEquals(Role.ADMIN.name(), session.getAttribute(SessionSupport.ROLE));
    }

    @Test
    void administratorLoginRejectsWrongPassword() throws Exception {
        mockMvc.perform(post("/admin/login")
                        .param("email", adminProperties.getEmail())
                        .param("password", "NotTheAdminPassword"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/admin/login*"));
    }

    @Test
    void beneficiaryLoginPopulatesSessionAndRedirectsToDashboard() throws Exception {
        User user = approvedBeneficiary("login.citizen@example.test");
        MockHttpSession session = new MockHttpSession();

        mockMvc.perform(post("/login")
                        .session(session)
                        .param("email", user.getEmail())
                        .param("password", "Secret@123")
                        .param("role", "BENEFICIARY"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/beneficiary/dashboard*"));

        assertEquals(Role.BENEFICIARY.name(), session.getAttribute(SessionSupport.ROLE));
        assertEquals(user.getUserId(), session.getAttribute(SessionSupport.USER_ID));
        assertNotNull(session.getAttribute(SessionSupport.BENEFICIARY_ID));
    }

    @Test
    void failedLoginRedirectsBackWithoutSessionIdentity() throws Exception {
        User user = approvedBeneficiary("login.citizen@example.test");
        MockHttpSession session = new MockHttpSession();

        mockMvc.perform(post("/login")
                        .session(session)
                        .param("email", user.getEmail())
                        .param("password", "Wrong@1234")
                        .param("role", "BENEFICIARY"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/login*"));

        assertNull(session.getAttribute(SessionSupport.ROLE));
    }

    @Test
    void logoutInvalidatesTheSession() throws Exception {
        MockHttpSession session = beneficiarySession();

        mockMvc.perform(get("/logout").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/?msg=loggedout"));

        assertTrue(session.isInvalid());
    }

    @Test
    void documentIsServedOnlyToItsOwner() throws Exception {
        User owner = approvedBeneficiary("owner@example.test");
        User stranger = approvedBeneficiary("stranger@example.test");
        Beneficiary ownerProfile = beneficiaryRepository.findFirstByUserId(owner.getUserId())
                .orElseThrow(AssertionError::new);
        Beneficiary strangerProfile = beneficiaryRepository.findFirstByUserId(stranger.getUserId())
                .orElseThrow(AssertionError::new);
        AadhaarVerification record = aadhaarRecord(ownerProfile.getBeneficiaryId(), "aadhaar/owner-test.pdf");

        MockHttpSession ownerSession = sessionFor(owner, ownerProfile);
        MockHttpSession strangerSession = sessionFor(stranger, strangerProfile);

        mockMvc.perform(get("/files/aadhaar/" + record.getVerificationId()).session(strangerSession))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/files/aadhaar/" + record.getVerificationId()).session(ownerSession))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/pdf"))
                .andExpect(header().string("Cache-Control", "no-store"));
    }

    @Test
    void fpsDealerAndAdministratorCanReadDocuments() throws Exception {
        User owner = approvedBeneficiary("owner@example.test");
        Beneficiary profile = beneficiaryRepository.findFirstByUserId(owner.getUserId())
                .orElseThrow(AssertionError::new);
        AadhaarVerification record = aadhaarRecord(profile.getBeneficiaryId(), "aadhaar/owner-test.pdf");

        MockHttpSession fps = new MockHttpSession();
        fps.setAttribute(SessionSupport.ROLE, Role.FPS.name());
        fps.setAttribute(SessionSupport.USER_ID, 999);

        MockHttpSession admin = new MockHttpSession();
        admin.setAttribute(SessionSupport.ADMIN, adminProperties.getEmail());
        admin.setAttribute(SessionSupport.ROLE, Role.ADMIN.name());

        mockMvc.perform(get("/files/aadhaar/" + record.getVerificationId()).session(fps))
                .andExpect(status().isOk());
        mockMvc.perform(get("/files/aadhaar/" + record.getVerificationId()).session(admin))
                .andExpect(status().isOk());
    }

    private User approvedBeneficiary(String email) {
        UserDTO dto = new UserDTO();
        dto.setFullName("Test Citizen");
        dto.setEmail(email);
        dto.setMobile("9876543210");
        dto.setPassword("Secret@123");
        dto.setRole("BENEFICIARY");
        User user = userService.register(dto);
        userService.approveUser(email);
        return userRepository.findById(user.getUserId()).orElseThrow(AssertionError::new);
    }

    private AadhaarVerification aadhaarRecord(Integer beneficiaryId, String relativePath) throws Exception {
        Path file = Paths.get(System.getProperty("java.io.tmpdir"), "janseva-test-uploads")
                .resolve("aadhaar").resolve("owner-test.pdf");
        Files.createDirectories(file.getParent());
        Files.write(file, "%PDF-1.4 test document".getBytes(StandardCharsets.US_ASCII));

        AadhaarVerification record = new AadhaarVerification();
        record.setBeneficiaryId(beneficiaryId);
        record.setAadhaarNo("999988887777");
        record.setAadhaarFile(relativePath);
        record.setVerificationStatus(VerificationStatus.APPROVED);
        record.setVerifiedDate(LocalDate.now());
        return aadhaarRepository.save(record);
    }

    private MockHttpSession beneficiarySession() {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(SessionSupport.ROLE, Role.BENEFICIARY.name());
        session.setAttribute(SessionSupport.USER_ID, 1);
        session.setAttribute(SessionSupport.BENEFICIARY_ID, 1);
        session.setAttribute(SessionSupport.USER_NAME, "Test Citizen");
        return session;
    }

    private MockHttpSession sessionFor(User user, Beneficiary profile) {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(SessionSupport.ROLE, Role.BENEFICIARY.name());
        session.setAttribute(SessionSupport.USER_ID, user.getUserId());
        session.setAttribute(SessionSupport.BENEFICIARY_ID, profile.getBeneficiaryId());
        session.setAttribute(SessionSupport.USER_NAME, user.getFullName());
        return session;
    }

    private MockHttpSession fpsSession() {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(SessionSupport.ROLE, Role.FPS.name());
        session.setAttribute(SessionSupport.USER_ID, 2);
        return session;
    }

    private MockHttpSession deliverySession() {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(SessionSupport.ROLE, Role.DELIVERY.name());
        session.setAttribute(SessionSupport.USER_ID, 3);
        return session;
    }
}
