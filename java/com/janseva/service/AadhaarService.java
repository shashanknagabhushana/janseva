package com.janseva.service;

import com.janseva.dto.AadhaarDTO;
import com.janseva.entity.AadhaarVerification;
import com.janseva.entity.VerificationStatus;
import com.janseva.exception.BusinessException;
import com.janseva.repository.AadhaarVerificationRepository;
import com.janseva.util.Dates;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AadhaarService {

    private final AadhaarVerificationRepository repository;
    private final FileStorageService fileStorageService;
    private final BeneficiaryService beneficiaryService;
    private final NotificationService notificationService;

    public AadhaarService(AadhaarVerificationRepository repository,
                          FileStorageService fileStorageService,
                          BeneficiaryService beneficiaryService,
                          NotificationService notificationService) {
        this.repository = repository;
        this.fileStorageService = fileStorageService;
        this.beneficiaryService = beneficiaryService;
        this.notificationService = notificationService;
    }

    @Transactional
    public void upload(Integer beneficiaryId, String aadhaarNo, MultipartFile file) {
        String normalized = aadhaarNo == null ? "" : aadhaarNo.trim();
        if (!normalized.matches("\\d{12}")) {
            throw new BusinessException("Aadhaar number must contain exactly 12 digits.");
        }
        Optional<AadhaarVerification> latest = repository
                .findFirstByBeneficiaryIdOrderByVerificationIdDesc(beneficiaryId);
        if (latest.isPresent() && latest.get().getVerificationStatus() == VerificationStatus.PENDING) {
            throw new BusinessException("Your Aadhaar document is already awaiting administrator verification.");
        }
        String stored = fileStorageService.storeAadhaar(file);

        AadhaarVerification entity = new AadhaarVerification();
        entity.setBeneficiaryId(beneficiaryId);
        entity.setAadhaarNo(normalized);
        entity.setAadhaarFile(stored);
        entity.setVerificationStatus(VerificationStatus.PENDING);
        repository.save(entity);
        notificationService.notifyBeneficiary(beneficiaryId, "Aadhaar submitted",
                "Your Aadhaar document was submitted successfully and is awaiting administrator verification. You can apply for a ration card after Aadhaar and e-KYC are approved and family details are complete.",
                "AADHAAR");
    }

    @Transactional(readOnly = true)
    public AadhaarDTO status(Integer beneficiaryId) {
        Optional<AadhaarVerification> optional = repository
                .findFirstByBeneficiaryIdOrderByVerificationIdDesc(beneficiaryId);
        return optional.map(this::toDto).orElse(null);
    }

    @Transactional(readOnly = true)
    public AadhaarVerification require(Integer verificationId) {
        return repository.findById(verificationId)
                .orElseThrow(() -> new BusinessException("Aadhaar record not found."));
    }

    @Transactional(readOnly = true)
    public List<AadhaarDTO> pending() {
        List<AadhaarDTO> result = new ArrayList<AadhaarDTO>();
        for (AadhaarVerification entity : repository
                .findByVerificationStatusOrderByVerificationIdAsc(VerificationStatus.PENDING)) {
            result.add(toDto(entity));
        }
        return result;
    }

    @Transactional
    public void approve(Integer verificationId) {
        AadhaarVerification entity = require(verificationId);
        if (entity.getVerificationStatus() != VerificationStatus.PENDING) {
            throw new BusinessException("This Aadhaar record has already been reviewed.");
        }
        entity.setVerificationStatus(VerificationStatus.APPROVED);
        entity.setVerifiedDate(LocalDate.now());
        repository.save(entity);
        notificationService.notifyBeneficiary(entity.getBeneficiaryId(), "Aadhaar approved",
                "Your Aadhaar document has been approved by the administrator. Complete family details and obtain e-KYC approval before applying for a ration card.",
                "AADHAAR");
    }

    @Transactional
    public void reject(Integer verificationId) {
        AadhaarVerification entity = require(verificationId);
        if (entity.getVerificationStatus() != VerificationStatus.PENDING) {
            throw new BusinessException("This Aadhaar record has already been reviewed.");
        }
        entity.setVerificationStatus(VerificationStatus.REJECTED);
        entity.setVerifiedDate(LocalDate.now());
        repository.save(entity);
        notificationService.notifyBeneficiary(entity.getBeneficiaryId(), "Aadhaar rejected",
                "Your Aadhaar document was rejected by the administrator. Please review the document and submit it again.",
                "AADHAAR");
    }

    @Transactional(readOnly = true)
    public boolean isApproved(Integer beneficiaryId) {
        return repository.findFirstByBeneficiaryIdOrderByVerificationIdDesc(beneficiaryId)
                .map(value -> value.getVerificationStatus() == VerificationStatus.APPROVED)
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public long pendingCount() {
        return repository.countByVerificationStatus(VerificationStatus.PENDING);
    }

    public AadhaarDTO toDto(AadhaarVerification entity) {
        AadhaarDTO dto = new AadhaarDTO();
        dto.setVerificationId(entity.getVerificationId());
        dto.setBeneficiaryId(entity.getBeneficiaryId());
        dto.setAadhaarNo(entity.getAadhaarNo());
        dto.setAadhaarFile(entity.getAadhaarFile());
        dto.setVerificationStatus(entity.getVerificationStatus() == null
                ? null : entity.getVerificationStatus().name());
        dto.setVerifiedDate(Dates.date(entity.getVerifiedDate()));
        dto.setBeneficiaryName(beneficiaryService.beneficiaryName(entity.getBeneficiaryId()));
        return dto;
    }
}
