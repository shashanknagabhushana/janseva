package com.janseva.service;

import com.janseva.dto.RationCardDTO;
import com.janseva.entity.RationCardApplication;
import com.janseva.exception.BusinessException;
import com.janseva.repository.RationCardApplicationRepository;
import com.janseva.repository.FamilyMemberRepository;
import com.janseva.repository.AadhaarVerificationRepository;
import com.janseva.repository.EkycVerificationRepository;
import com.janseva.entity.FamilyMember;
import com.janseva.entity.VerificationStatus;
import com.janseva.util.Dates;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class RationCardService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final RationCardApplicationRepository repository;
    private final BeneficiaryService beneficiaryService;
    private final FamilyMemberRepository familyMemberRepository;
    private final AadhaarVerificationRepository aadhaarRepository;
    private final EkycVerificationRepository ekycRepository;
    private final NotificationService notificationService;

    public RationCardService(RationCardApplicationRepository repository,
                             BeneficiaryService beneficiaryService,
                             FamilyMemberRepository familyMemberRepository,
                             AadhaarVerificationRepository aadhaarRepository,
                             EkycVerificationRepository ekycRepository,
                             NotificationService notificationService) {
        this.repository = repository;
        this.beneficiaryService = beneficiaryService;
        this.familyMemberRepository = familyMemberRepository;
        this.aadhaarRepository = aadhaarRepository;
        this.ekycRepository = ekycRepository;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public List<String> applicationBlockers(Integer beneficiaryId) {
        List<String> blockers = new ArrayList<String>();
        List<FamilyMember> family = familyMemberRepository.findByBeneficiaryIdOrderByMemberIdAsc(beneficiaryId);
        if (family.isEmpty()) {
            blockers.add("Add at least one family member before applying for a ration card.");
        } else {
            for (FamilyMember member : family) {
                if (member.getAadhaarNo() == null || !member.getAadhaarNo().matches("\\d{12}")) {
                    blockers.add("Enter a valid 12-digit Aadhaar number for every family member. Check: " + member.getMemberName() + ".");
                    break;
                }
            }
        }
        boolean aadhaarApproved = aadhaarRepository
                .findFirstByBeneficiaryIdOrderByVerificationIdDesc(beneficiaryId)
                .map(a -> a.getVerificationStatus() == VerificationStatus.APPROVED).orElse(false);
        if (!aadhaarApproved) {
            String status = aadhaarRepository.findFirstByBeneficiaryIdOrderByVerificationIdDesc(beneficiaryId)
                    .map(a -> a.getVerificationStatus() == null ? "NOT SUBMITTED" : a.getVerificationStatus().name())
                    .orElse("NOT SUBMITTED");
            blockers.add("Your Aadhaar document must be approved by the administrator (current status: " + status + ").");
        }
        boolean ekycApproved = ekycRepository
                .findFirstByBeneficiaryIdOrderByEkycIdDesc(beneficiaryId)
                .map(e -> e.getStatus() == VerificationStatus.APPROVED).orElse(false);
        if (!ekycApproved) {
            String status = ekycRepository.findFirstByBeneficiaryIdOrderByEkycIdDesc(beneficiaryId)
                    .map(e -> e.getStatus() == null ? "NOT SUBMITTED" : e.getStatus().name())
                    .orElse("NOT SUBMITTED");
            blockers.add("Your e-KYC photograph must be approved by the administrator (current status: " + status + ").");
        }
        return blockers;
    }

    @Transactional(readOnly = true)
    public boolean canApply(Integer beneficiaryId) {
        return applicationBlockers(beneficiaryId).isEmpty();
    }

    @Transactional
    public RationCardApplication apply(Integer beneficiaryId, String cardType,
                                       BigDecimal annualIncome) {
        String normalizedType = cardType == null ? "" : cardType.trim().toUpperCase(Locale.ROOT);
        if (!normalizedType.equals("APL") && !normalizedType.equals("BPL")
                && !normalizedType.equals("AAY")) {
            throw new BusinessException("Please select a valid ration card type (APL, BPL or AAY).");
        }
        if (annualIncome == null || annualIncome.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Annual income must be zero or greater.");
        }

        List<String> blockers = applicationBlockers(beneficiaryId);
        if (!blockers.isEmpty()) {
            throw new BusinessException("You cannot apply for a ration card yet: " + blockers.get(0));
        }

        Optional<RationCardApplication> latest = repository
                .findFirstByBeneficiaryIdOrderByApplicationIdDesc(beneficiaryId);
        if (latest.isPresent()) {
            String status = latest.get().getStatus();
            if ("PENDING".equals(status)) {
                throw new BusinessException("You already have a ration card application awaiting review.");
            }
            if ("APPROVED".equals(status)) {
                throw new BusinessException("You already hold an approved ration card.");
            }
        }

        RationCardApplication application = new RationCardApplication();
        application.setBeneficiaryId(beneficiaryId);
        application.setCardType(normalizedType);
        // Family size is derived from the authoritative family-member table.
        application.setFamilyCount(beneficiaryService.familyCount(beneficiaryId));
        application.setAnnualIncome(annualIncome);
        application.setApplicationDate(LocalDateTime.now());
        application.setStatus("PENDING");
        RationCardApplication saved = repository.save(application);
        notificationService.notifyBeneficiary(beneficiaryId, "Ration card application submitted",
                "Your ration card application was submitted successfully and is awaiting administrator review.",
                "RATION_CARD");
        return saved;
    }

    @Transactional(readOnly = true)
    public RationCardDTO status(Integer beneficiaryId) {
        return repository.findFirstByBeneficiaryIdOrderByApplicationIdDesc(beneficiaryId)
                .map(this::toDto).orElse(null);
    }

    @Transactional(readOnly = true)
    public Optional<RationCardApplication> latest(Integer beneficiaryId) {
        return repository.findFirstByBeneficiaryIdOrderByApplicationIdDesc(beneficiaryId);
    }

    @Transactional(readOnly = true)
    public RationCardApplication require(Integer applicationId) {
        return repository.findById(applicationId)
                .orElseThrow(() -> new BusinessException("Ration card application not found."));
    }

    @Transactional(readOnly = true)
    public List<RationCardDTO> pending() {
        List<RationCardDTO> result = new ArrayList<RationCardDTO>();
        for (RationCardApplication application : repository.findByStatusOrderByApplicationIdAsc("PENDING")) {
            result.add(toDto(application));
        }
        return result;
    }

    @Transactional
    public String approve(Integer applicationId) {
        RationCardApplication application = require(applicationId);
        if (!"PENDING".equals(application.getStatus())) {
            throw new BusinessException("This application has already been reviewed.");
        }
        String cardNo = generateCardNumber();
        application.setStatus("APPROVED");
        application.setRationCardNo(cardNo);
        application.setApprovedDate(LocalDateTime.now());
        repository.save(application);
        notificationService.notifyBeneficiary(application.getBeneficiaryId(), "Ration card approved",
                "Your ration card application has been approved. Your ration card number is " + cardNo + ".",
                "RATION_CARD");
        return cardNo;
    }

    @Transactional
    public void reject(Integer applicationId, String remarks) {
        RationCardApplication application = require(applicationId);
        if (!"PENDING".equals(application.getStatus())) {
            throw new BusinessException("This application has already been reviewed.");
        }
        application.setStatus("REJECTED");
        application.setRemarks(remarks == null || remarks.trim().isEmpty()
                ? "Rejected by administrator" : remarks.trim());
        repository.save(application);
        notificationService.notifyBeneficiary(application.getBeneficiaryId(), "Ration card application rejected",
                "Your ration card application was rejected. Administrator remarks: " + application.getRemarks(),
                "RATION_CARD");
    }

    @Transactional(readOnly = true)
    public boolean isApproved(Integer beneficiaryId) {
        return repository.findFirstByBeneficiaryIdOrderByApplicationIdDesc(beneficiaryId)
                .map(value -> "APPROVED".equals(value.getStatus())
                        && value.getRationCardNo() != null
                        && !value.getRationCardNo().trim().isEmpty())
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public long pendingCount() {
        return repository.countByStatus("PENDING");
    }

    public RationCardDTO toDto(RationCardApplication entity) {
        RationCardDTO dto = new RationCardDTO();
        dto.setApplicationId(entity.getApplicationId());
        dto.setBeneficiaryId(entity.getBeneficiaryId());
        dto.setCardType(entity.getCardType());
        dto.setFamilyCount(entity.getFamilyCount());
        dto.setAnnualIncome(entity.getAnnualIncome());
        dto.setStatus(entity.getStatus());
        dto.setRationCardNo(entity.getRationCardNo());
        dto.setApplicationDate(Dates.dateTime(entity.getApplicationDate()));
        dto.setApprovedDate(Dates.dateTime(entity.getApprovedDate()));
        dto.setBeneficiaryName(beneficiaryService.beneficiaryName(entity.getBeneficiaryId()));
        return dto;
    }

    private String generateCardNumber() {
        return "RC" + System.currentTimeMillis() + String.format("%04d", RANDOM.nextInt(10000));
    }
}
