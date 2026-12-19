package com.janseva.service;

import com.janseva.dto.IssueOutcome;
import com.janseva.dto.VerifyBeneficiaryDTO;
import com.janseva.entity.AadhaarVerification;
import com.janseva.entity.Beneficiary;
import com.janseva.entity.DeliveryRequest;
import com.janseva.entity.EkycVerification;
import com.janseva.entity.FamilyMember;
import com.janseva.entity.FpsStock;
import com.janseva.entity.RationCardApplication;
import com.janseva.entity.RationTransaction;
import com.janseva.entity.Role;
import com.janseva.entity.User;
import com.janseva.entity.UserStatus;
import com.janseva.entity.VerificationStatus;
import com.janseva.repository.AadhaarVerificationRepository;
import com.janseva.repository.BeneficiaryRepository;
import com.janseva.repository.DeliveryRequestRepository;
import com.janseva.repository.EkycVerificationRepository;
import com.janseva.repository.FamilyMemberRepository;
import com.janseva.repository.FpsStockRepository;
import com.janseva.repository.RationCardApplicationRepository;
import com.janseva.repository.RationTransactionRepository;
import com.janseva.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies the ration entitlement formula, the full eligibility gate,
 * duplicate monthly prevention, atomic stock deduction and the
 * home-delivery side effect against a real JPA persistence context.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class RationServiceIntegrationTest {

    @Autowired private RationService rationService;
    @Autowired private BeneficiaryService beneficiaryService;
    @Autowired private UserRepository userRepository;
    @Autowired private BeneficiaryRepository beneficiaryRepository;
    @Autowired private FamilyMemberRepository familyMemberRepository;
    @Autowired private AadhaarVerificationRepository aadhaarRepository;
    @Autowired private EkycVerificationRepository ekycRepository;
    @Autowired private RationCardApplicationRepository rationCardRepository;
    @Autowired private RationTransactionRepository transactionRepository;
    @Autowired private FpsStockRepository stockRepository;
    @Autowired private DeliveryRequestRepository deliveryRequestRepository;

    private Fixture fixture;

    @BeforeEach
    void setUp() {
        fixture = createFixture("APL", 2, true, true, true,
                new BigDecimal("1000"));
    }

    @Test
    void familyCountIncludesPrimaryBeneficiary() {
        assertEquals(3, beneficiaryService.familyCount(fixture.beneficiaryId));
    }

    @Test
    void aplEntitlementIsPerMember() {
        VerifyBeneficiaryDTO dto = rationService.assess(fixture.beneficiaryId, fixture.fpsUserId);
        assertTrue(dto.isEligible(), dto.getDenialReason());
        assertQty("6.00", dto.getRiceQty());
        assertQty("3.00", dto.getWheatQty());
        assertQty("1.50", dto.getSugarQty());
        assertQty("3.00", dto.getKeroseneQty());
    }

    @Test
    void bplEntitlementIsPerMember() {
        useCardType("BPL");
        VerifyBeneficiaryDTO dto = rationService.assess(fixture.beneficiaryId, fixture.fpsUserId);
        assertTrue(dto.isEligible(), dto.getDenialReason());
        assertQty("15.00", dto.getRiceQty());
        assertQty("6.00", dto.getWheatQty());
        assertQty("3.00", dto.getSugarQty());
        assertQty("3.00", dto.getKeroseneQty());
    }

    @Test
    void aayEntitlementIsPerMember() {
        useCardType("AAY");
        VerifyBeneficiaryDTO dto = rationService.assess(fixture.beneficiaryId, fixture.fpsUserId);
        assertTrue(dto.isEligible(), dto.getDenialReason());
        assertQty("30.00", dto.getRiceQty());
        assertQty("15.00", dto.getWheatQty());
        assertQty("6.00", dto.getSugarQty());
        assertQty("6.00", dto.getKeroseneQty());
    }

    @Test
    void issuingRationRecordsTransactionAndDeductsStockAtomically() {
        IssueOutcome outcome = rationService.issue(fixture.beneficiaryId, fixture.fpsUserId, "FPS");

        assertEquals(IssueOutcome.Status.SUCCESS, outcome.getStatus());
        assertNotNull(outcome.getTransactionId());

        RationTransaction transaction = transactionRepository
                .findFirstByBeneficiaryIdOrderByTransactionIdDesc(fixture.beneficiaryId)
                .orElseThrow(AssertionError::new);
        assertEquals("RC-TEST-1", transaction.getRationCardNo());
        assertEquals(0, new BigDecimal("6.00").compareTo(transaction.getRiceQty()));
        assertEquals(rationService.currentMonth(), transaction.getCollectionMonth());

        FpsStock stock = stockRepository.findFirstByFpsUserIdOrderByStockIdAsc(fixture.fpsUserId)
                .orElseThrow(AssertionError::new);
        assertEquals(0, new BigDecimal("994.00").compareTo(stock.getRiceQty()));
        assertEquals(0, new BigDecimal("997.00").compareTo(stock.getWheatQty()));
        assertEquals(0, new BigDecimal("998.50").compareTo(stock.getSugarQty()));
        assertEquals(0, new BigDecimal("997.00").compareTo(stock.getKeroseneQty()));
    }

    @Test
    void duplicateMonthlyCollectionIsRejectedAndStockIsUnchanged() {
        IssueOutcome first = rationService.issue(fixture.beneficiaryId, fixture.fpsUserId, "FPS");
        assertEquals(IssueOutcome.Status.SUCCESS, first.getStatus());

        BigDecimal stockAfterFirst = stockRepository
                .findFirstByFpsUserIdOrderByStockIdAsc(fixture.fpsUserId)
                .orElseThrow(AssertionError::new).getRiceQty();

        IssueOutcome second = rationService.issue(fixture.beneficiaryId, fixture.fpsUserId, "FPS");
        assertEquals(IssueOutcome.Status.ALREADY_COLLECTED, second.getStatus());
        assertEquals(1, transactionRepository.countByBeneficiaryIdAndCollectionMonth(
                fixture.beneficiaryId, rationService.currentMonth()));

        BigDecimal stockAfterSecond = stockRepository
                .findFirstByFpsUserIdOrderByStockIdAsc(fixture.fpsUserId)
                .orElseThrow(AssertionError::new).getRiceQty();
        assertEquals(0, stockAfterFirst.compareTo(stockAfterSecond));
    }

    @Test
    void issuingIsRejectedWhenAadhaarIsNotApproved() {
        AadhaarVerification aadhaar = aadhaarRepository
                .findFirstByBeneficiaryIdOrderByVerificationIdDesc(fixture.beneficiaryId)
                .orElseThrow(AssertionError::new);
        aadhaar.setVerificationStatus(VerificationStatus.PENDING);
        aadhaarRepository.save(aadhaar);

        IssueOutcome outcome = rationService.issue(fixture.beneficiaryId, fixture.fpsUserId, "FPS");
        assertEquals(IssueOutcome.Status.NOT_ELIGIBLE, outcome.getStatus());
        assertTrue(outcome.getMessage().contains("Aadhaar"));
        assertFalse(rationService.alreadyCollected(fixture.beneficiaryId));
    }

    @Test
    void issuingIsRejectedWhenPhotoVerificationIsNotApproved() {
        EkycVerification ekyc = ekycRepository
                .findFirstByBeneficiaryIdOrderByEkycIdDesc(fixture.beneficiaryId)
                .orElseThrow(AssertionError::new);
        ekyc.setStatus(VerificationStatus.REJECTED);
        ekycRepository.save(ekyc);

        IssueOutcome outcome = rationService.issue(fixture.beneficiaryId, fixture.fpsUserId, "FPS");
        assertEquals(IssueOutcome.Status.NOT_ELIGIBLE, outcome.getStatus());
        assertTrue(outcome.getMessage().contains("e-KYC"));
    }

    @Test
    void issuingIsRejectedWhenStockIsInsufficient() {
        FpsStock stock = stockRepository.findFirstByFpsUserIdOrderByStockIdAsc(fixture.fpsUserId)
                .orElseThrow(AssertionError::new);
        stock.setRiceQty(new BigDecimal("5.00"));
        stockRepository.save(stock);

        IssueOutcome outcome = rationService.issue(fixture.beneficiaryId, fixture.fpsUserId, "FPS");
        assertEquals(IssueOutcome.Status.NOT_ELIGIBLE, outcome.getStatus());
        assertTrue(outcome.getMessage().contains("sufficient stock"));
        assertEquals(0, transactionRepository.countByBeneficiaryIdAndCollectionMonth(
                fixture.beneficiaryId, rationService.currentMonth()));
    }

    @Test
    void homeDeliveryCreatesPendingDeliveryRequest() {
        IssueOutcome outcome = rationService.issue(fixture.beneficiaryId, fixture.fpsUserId, "HOME");
        assertEquals(IssueOutcome.Status.SUCCESS, outcome.getStatus());

        DeliveryRequest request = deliveryRequestRepository.findAllByOrderByDeliveryIdDesc().get(0);
        assertEquals("PENDING", request.getStatus());
        assertEquals(fixture.beneficiaryId, request.getBeneficiaryId());
        assertQty("6.00", request.getRiceQty());
    }

    @Test
    void pendingAccountIsNotEligible() {
        User user = userRepository.findById(fixture.beneficiaryUserId).orElseThrow(AssertionError::new);
        user.setStatus(UserStatus.PENDING);
        userRepository.save(user);

        VerifyBeneficiaryDTO dto = rationService.assess(fixture.beneficiaryId, fixture.fpsUserId);
        assertFalse(dto.isEligible());
        assertTrue(dto.getDenialReason().contains("not approved"));
    }

    private void useCardType(String cardType) {
        RationCardApplication card = rationCardRepository
                .findFirstByBeneficiaryIdOrderByApplicationIdDesc(fixture.beneficiaryId)
                .orElseThrow(AssertionError::new);
        card.setCardType(cardType);
        rationCardRepository.save(card);
    }

    private void assertQty(String expected, BigDecimal actual) {
        assertNotNull(actual);
        assertEquals(0, new BigDecimal(expected).compareTo(actual),
                "Expected " + expected + " but was " + actual);
    }

    private Fixture createFixture(String cardType, int extraMembers,
                                  boolean approvedAadhaar, boolean approvedPhoto,
                                  boolean approvedCard, BigDecimal stock) {
        User beneficiaryUser = new User();
        beneficiaryUser.setFullName("Test Beneficiary");
        beneficiaryUser.setEmail("ration-" + System.nanoTime() + "@example.test");
        beneficiaryUser.setMobile("9000000001");
        beneficiaryUser.setPassword("$2a$10$abcdefghijklmnopqrstuv");
        beneficiaryUser.setRole(Role.BENEFICIARY);
        beneficiaryUser.setStatus(UserStatus.APPROVED);
        beneficiaryUser.setCreatedAt(LocalDateTime.now());
        beneficiaryUser = userRepository.save(beneficiaryUser);

        Beneficiary beneficiary = new Beneficiary();
        beneficiary.setUserId(beneficiaryUser.getUserId());
        beneficiary.setAddress("1 Test Street");
        beneficiary = beneficiaryRepository.save(beneficiary);

        for (int i = 0; i < extraMembers; i++) {
            FamilyMember member = new FamilyMember();
            member.setBeneficiaryId(beneficiary.getBeneficiaryId());
            member.setMemberName("Member " + i);
            member.setAge(10 + i);
            member.setRelation("Child");
            familyMemberRepository.save(member);
        }

        AadhaarVerification aadhaar = new AadhaarVerification();
        aadhaar.setBeneficiaryId(beneficiary.getBeneficiaryId());
        aadhaar.setAadhaarNo("999988887777");
        aadhaar.setVerificationStatus(approvedAadhaar
                ? VerificationStatus.APPROVED : VerificationStatus.PENDING);
        aadhaar.setVerifiedDate(approvedAadhaar ? LocalDate.now() : null);
        aadhaarRepository.save(aadhaar);

        EkycVerification ekyc = new EkycVerification();
        ekyc.setBeneficiaryId(beneficiary.getBeneficiaryId());
        ekyc.setPhotoFile("ekyc/test.png");
        ekyc.setStatus(approvedPhoto ? VerificationStatus.APPROVED : VerificationStatus.PENDING);
        ekyc.setSubmittedDate(LocalDateTime.now());
        ekycRepository.save(ekyc);

        RationCardApplication card = new RationCardApplication();
        card.setBeneficiaryId(beneficiary.getBeneficiaryId());
        card.setCardType(cardType);
        card.setFamilyCount(extraMembers + 1);
        card.setAnnualIncome(new BigDecimal("48000.00"));
        card.setApplicationDate(LocalDateTime.now());
        card.setStatus(approvedCard ? "APPROVED" : "PENDING");
        card.setRationCardNo(approvedCard ? "RC-TEST-1" : null);
        rationCardRepository.save(card);

        User fps = new User();
        fps.setFullName("Test FPS");
        fps.setEmail("fps-" + System.nanoTime() + "@example.test");
        fps.setMobile("9000000002");
        fps.setPassword("$2a$10$abcdefghijklmnopqrstuv");
        fps.setRole(Role.FPS);
        fps.setStatus(UserStatus.APPROVED);
        fps.setCreatedAt(LocalDateTime.now());
        fps = userRepository.save(fps);

        FpsStock fpsStock = new FpsStock();
        fpsStock.setFpsUserId(fps.getUserId());
        fpsStock.setRiceQty(stock);
        fpsStock.setWheatQty(stock);
        fpsStock.setSugarQty(stock);
        fpsStock.setKeroseneQty(stock);
        fpsStock.setLastUpdated(LocalDateTime.now());
        stockRepository.save(fpsStock);

        Fixture result = new Fixture();
        result.beneficiaryUserId = beneficiaryUser.getUserId();
        result.beneficiaryId = beneficiary.getBeneficiaryId();
        result.fpsUserId = fps.getUserId();
        return result;
    }

    private static final class Fixture {
        private Integer beneficiaryUserId;
        private Integer beneficiaryId;
        private Integer fpsUserId;
    }
}
