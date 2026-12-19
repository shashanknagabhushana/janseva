package com.janseva.service;

import com.janseva.dto.IssueOutcome;
import com.janseva.dto.RationTransactionDTO;
import com.janseva.dto.VerifyBeneficiaryDTO;
import com.janseva.entity.AadhaarVerification;
import com.janseva.entity.Beneficiary;
import com.janseva.entity.EkycVerification;
import com.janseva.entity.FpsStock;
import com.janseva.entity.RationCardApplication;
import com.janseva.entity.RationTransaction;
import com.janseva.entity.User;
import com.janseva.entity.UserStatus;
import com.janseva.entity.VerificationStatus;
import com.janseva.event.RationIssuedEvent;
import com.janseva.exception.BusinessException;
import com.janseva.repository.AadhaarVerificationRepository;
import com.janseva.repository.BeneficiaryRepository;
import com.janseva.repository.DeliveryRequestRepository;
import com.janseva.repository.EkycVerificationRepository;
import com.janseva.repository.FpsStockRepository;
import com.janseva.repository.RationCardApplicationRepository;
import com.janseva.repository.RationTransactionRepository;
import com.janseva.repository.UserRepository;
import com.janseva.util.Dates;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class RationService {

    private final BeneficiaryRepository beneficiaryRepository;
    private final UserRepository userRepository;
    private final AadhaarVerificationRepository aadhaarRepository;
    private final EkycVerificationRepository ekycRepository;
    private final RationCardApplicationRepository rationCardRepository;
    private final RationTransactionRepository transactionRepository;
    private final FpsStockRepository stockRepository;
    private final DeliveryRequestRepository deliveryRepository;
    private final BeneficiaryService beneficiaryService;
    private final ApplicationEventPublisher eventPublisher;

    public RationService(BeneficiaryRepository beneficiaryRepository,
                         UserRepository userRepository,
                         AadhaarVerificationRepository aadhaarRepository,
                         EkycVerificationRepository ekycRepository,
                         RationCardApplicationRepository rationCardRepository,
                         RationTransactionRepository transactionRepository,
                         FpsStockRepository stockRepository,
                         DeliveryRequestRepository deliveryRepository,
                         BeneficiaryService beneficiaryService,
                         ApplicationEventPublisher eventPublisher) {
        this.beneficiaryRepository = beneficiaryRepository;
        this.userRepository = userRepository;
        this.aadhaarRepository = aadhaarRepository;
        this.ekycRepository = ekycRepository;
        this.rationCardRepository = rationCardRepository;
        this.transactionRepository = transactionRepository;
        this.stockRepository = stockRepository;
        this.deliveryRepository = deliveryRepository;
        this.beneficiaryService = beneficiaryService;
        this.eventPublisher = eventPublisher;
    }

    public String currentMonth() {
        return Dates.month(LocalDate.now());
    }

    @Transactional(readOnly = true)
    public VerifyBeneficiaryDTO assess(Integer beneficiaryId, Integer fpsUserId) {
        Optional<Beneficiary> optional = beneficiaryRepository.findById(beneficiaryId);
        if (!optional.isPresent()) {
            throw new BusinessException("Beneficiary not found.");
        }
        Beneficiary beneficiary = optional.get();
        User user = userRepository.findById(beneficiary.getUserId())
                .orElseThrow(() -> new BusinessException("Beneficiary account not found."));

        VerifyBeneficiaryDTO dto = new VerifyBeneficiaryDTO();
        dto.setBeneficiaryId(beneficiaryId);
        dto.setBeneficiaryName(user.getFullName());
        dto.setFamilyCount(beneficiaryService.familyCount(beneficiaryId));
        dto.setCollectionMonth(currentMonth());

        String failures = "";

        if (user.getStatus() != UserStatus.APPROVED) {
            failures = append(failures, "Account is not approved");
        }

        AadhaarVerification aadhaar = aadhaarRepository
                .findFirstByBeneficiaryIdOrderByVerificationIdDesc(beneficiaryId).orElse(null);
        dto.setAadhaarStatus(aadhaar == null || aadhaar.getVerificationStatus() == null
                ? "NOT SUBMITTED" : aadhaar.getVerificationStatus().name());
        if (aadhaar == null || aadhaar.getVerificationStatus() != VerificationStatus.APPROVED) {
            failures = append(failures, "Aadhaar verification is not approved");
        }

        EkycVerification ekyc = ekycRepository
                .findFirstByBeneficiaryIdOrderByEkycIdDesc(beneficiaryId).orElse(null);
        dto.setEkycStatus(ekyc == null || ekyc.getStatus() == null
                ? "NOT SUBMITTED" : ekyc.getStatus().name());
        // Face/photo status is the e-KYC decision; no separate biometric matcher exists.
        dto.setFaceStatus(dto.getEkycStatus());
        if (ekyc == null || ekyc.getStatus() != VerificationStatus.APPROVED) {
            failures = append(failures, "e-KYC/photo verification is not approved");
        }

        RationCardApplication card = rationCardRepository
                .findFirstByBeneficiaryIdOrderByApplicationIdDesc(beneficiaryId).orElse(null);
        dto.setRationStatus(card == null ? "NOT APPLIED" : card.getStatus());
        dto.setCardType(card == null ? null : card.getCardType());
        dto.setRationCardNo(card == null ? null : card.getRationCardNo());
        if (card == null || !"APPROVED".equals(card.getStatus())
                || card.getRationCardNo() == null || card.getRationCardNo().trim().isEmpty()) {
            failures = append(failures, "Ration card is not approved");
        }

        if (card != null) {
            calculateQuantities(dto, card.getCardType(), dto.getFamilyCount());
        } else {
            dto.setRiceQty(BigDecimal.ZERO);
            dto.setWheatQty(BigDecimal.ZERO);
            dto.setSugarQty(BigDecimal.ZERO);
            dto.setKeroseneQty(BigDecimal.ZERO);
        }

        boolean collected = alreadyCollected(beneficiaryId);
        dto.setAlreadyCollected(collected);
        if (collected) {
            failures = append(failures, "Ration has already been collected for " + currentMonth());
        }

        if (fpsUserId != null) {
            FpsStock stock = stockRepository.findFirstByFpsUserIdOrderByStockIdAsc(fpsUserId).orElse(null);
            if (stock == null) {
                failures = append(failures, "Fair price shop stock is not available");
            } else if (!hasSufficientStock(stock, dto)) {
                failures = append(failures, "Fair price shop does not have sufficient stock");
            }
        }

        dto.setEligible(failures.isEmpty());
        dto.setDenialReason(failures.isEmpty() ? null : failures);
        return dto;
    }

    @Transactional
    public IssueOutcome issue(Integer beneficiaryId, Integer fpsUserId, String deliveryMode) {
        Beneficiary beneficiary = beneficiaryRepository.findForUpdateById(beneficiaryId)
                .orElseThrow(() -> new BusinessException("Beneficiary not found."));

        VerifyBeneficiaryDTO assessment = assess(beneficiaryId, fpsUserId);
        if (assessment.isAlreadyCollected()) {
            return new IssueOutcome(IssueOutcome.Status.ALREADY_COLLECTED,
                    "Ration has already been collected for " + currentMonth() + ".");
        }
        if (!assessment.isEligible()) {
            return new IssueOutcome(IssueOutcome.Status.NOT_ELIGIBLE, assessment.getDenialReason());
        }

        FpsStock stock = stockRepository.findForUpdateByFpsUserId(fpsUserId).orElse(null);
        if (stock == null || !hasSufficientStock(stock, assessment)) {
            return new IssueOutcome(IssueOutcome.Status.INSUFFICIENT_STOCK,
                    "The fair price shop does not have sufficient stock for this issue.");
        }

        RationTransaction transaction = new RationTransaction();
        transaction.setBeneficiaryId(beneficiaryId);
        transaction.setRationCardNo(assessment.getRationCardNo());
        transaction.setRiceQty(assessment.getRiceQty());
        transaction.setWheatQty(assessment.getWheatQty());
        transaction.setSugarQty(assessment.getSugarQty());
        transaction.setKeroseneQty(assessment.getKeroseneQty());
        transaction.setIssuedDate(LocalDateTime.now());
        transaction.setFpsUserId(fpsUserId);
        transaction.setCollectionMonth(currentMonth());

        try {
            transaction = transactionRepository.saveAndFlush(transaction);
        } catch (DataIntegrityViolationException ex) {
            // The database unique key (beneficiary_id, collection_month) caught a race.
            throw new BusinessException("Ration has already been collected for " + currentMonth() + ".");
        }

        stock.setRiceQty(stock.getRiceQty().subtract(assessment.getRiceQty()));
        stock.setWheatQty(stock.getWheatQty().subtract(assessment.getWheatQty()));
        stock.setSugarQty(stock.getSugarQty().subtract(assessment.getSugarQty()));
        stock.setKeroseneQty(stock.getKeroseneQty().subtract(assessment.getKeroseneQty()));
        stock.setLastUpdated(LocalDateTime.now());
        stockRepository.save(stock);

        if ("HOME".equalsIgnoreCase(deliveryMode)) {
            createDeliveryRequest(beneficiary, assessment);
        }

        User user = userRepository.findById(beneficiary.getUserId()).orElse(null);
        if (user != null) {
            eventPublisher.publishEvent(new RationIssuedEvent(user.getEmail(), user.getFullName(),
                    assessment.getRationCardNo(), assessment.getRiceQty(), assessment.getWheatQty(),
                    assessment.getSugarQty(), assessment.getKeroseneQty()));
        }

        return new IssueOutcome(IssueOutcome.Status.SUCCESS,
                "Ration issued successfully.", transaction.getTransactionId());
    }

    @Transactional(readOnly = true)
    public boolean alreadyCollected(Integer beneficiaryId) {
        String month = currentMonth();
        if (transactionRepository.existsByBeneficiaryIdAndCollectionMonth(beneficiaryId, month)) {
            return true;
        }
        LocalDate today = LocalDate.now();
        return transactionRepository.countLegacyRowsForMonth(
                beneficiaryId, today.getYear(), today.getMonthValue()) > 0;
    }

    @Transactional(readOnly = true)
    public List<RationTransactionDTO> historyForBeneficiary(Integer beneficiaryId) {
        List<RationTransactionDTO> result = new ArrayList<RationTransactionDTO>();
        for (RationTransaction transaction : transactionRepository
                .findByBeneficiaryIdOrderByIssuedDateDesc(beneficiaryId)) {
            result.add(toDto(transaction));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<RationTransactionDTO> allTransactions() {
        List<RationTransactionDTO> result = new ArrayList<RationTransactionDTO>();
        for (RationTransaction transaction : transactionRepository.findAllByOrderByIssuedDateDesc()) {
            result.add(toDto(transaction));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public long countThisMonth() {
        return transactionRepository.countByCollectionMonth(currentMonth());
    }

    private void createDeliveryRequest(Beneficiary beneficiary, VerifyBeneficiaryDTO assessment) {
        User user = userRepository.findById(beneficiary.getUserId()).orElse(null);
        com.janseva.entity.DeliveryRequest request = new com.janseva.entity.DeliveryRequest();
        request.setBeneficiaryId(beneficiary.getBeneficiaryId());
        request.setRationCardNo(assessment.getRationCardNo());
        request.setDeliveryAddress(beneficiary.getAddress());
        request.setMobile(user == null ? null : user.getMobile());
        request.setRiceQty(assessment.getRiceQty());
        request.setWheatQty(assessment.getWheatQty());
        request.setSugarQty(assessment.getSugarQty());
        request.setKeroseneQty(assessment.getKeroseneQty());
        request.setRequestDate(LocalDateTime.now());
        request.setStatus("PENDING");
        deliveryRepository.save(request);
    }

    private boolean hasSufficientStock(FpsStock stock, VerifyBeneficiaryDTO dto) {
        return safe(stock.getRiceQty()).compareTo(dto.getRiceQty()) >= 0
                && safe(stock.getWheatQty()).compareTo(dto.getWheatQty()) >= 0
                && safe(stock.getSugarQty()).compareTo(dto.getSugarQty()) >= 0
                && safe(stock.getKeroseneQty()).compareTo(dto.getKeroseneQty()) >= 0;
    }

    private BigDecimal safe(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    public RationTransactionDTO toDto(RationTransaction transaction) {
        RationTransactionDTO dto = new RationTransactionDTO();
        dto.setTransactionId(transaction.getTransactionId());
        dto.setBeneficiaryId(transaction.getBeneficiaryId());
        dto.setRationCardNo(transaction.getRationCardNo());
        dto.setRiceQty(transaction.getRiceQty());
        dto.setWheatQty(transaction.getWheatQty());
        dto.setSugarQty(transaction.getSugarQty());
        dto.setKeroseneQty(transaction.getKeroseneQty());
        dto.setIssuedDate(Dates.dateTime(transaction.getIssuedDate()));
        dto.setCollectionMonth(transaction.getCollectionMonth());
        dto.setFpsUserId(transaction.getFpsUserId());
        dto.setBeneficiaryName(beneficiaryService.beneficiaryName(transaction.getBeneficiaryId()));
        return dto;
    }

    private void calculateQuantities(VerifyBeneficiaryDTO dto, String cardType, int familyCount) {
        BigDecimal count = BigDecimal.valueOf(familyCount);
        if ("APL".equalsIgnoreCase(cardType)) {
            dto.setRiceQty(count.multiply(new BigDecimal("2")));
            dto.setWheatQty(count.multiply(new BigDecimal("1")));
            dto.setSugarQty(count.multiply(new BigDecimal("0.5")));
            dto.setKeroseneQty(count.multiply(new BigDecimal("1")));
        } else if ("BPL".equalsIgnoreCase(cardType)) {
            dto.setRiceQty(count.multiply(new BigDecimal("5")));
            dto.setWheatQty(count.multiply(new BigDecimal("2")));
            dto.setSugarQty(count.multiply(new BigDecimal("1")));
            dto.setKeroseneQty(count.multiply(new BigDecimal("1")));
        } else if ("AAY".equalsIgnoreCase(cardType)) {
            dto.setRiceQty(count.multiply(new BigDecimal("10")));
            dto.setWheatQty(count.multiply(new BigDecimal("5")));
            dto.setSugarQty(count.multiply(new BigDecimal("2")));
            dto.setKeroseneQty(count.multiply(new BigDecimal("2")));
        } else {
            dto.setRiceQty(BigDecimal.ZERO);
            dto.setWheatQty(BigDecimal.ZERO);
            dto.setSugarQty(BigDecimal.ZERO);
            dto.setKeroseneQty(BigDecimal.ZERO);
        }
    }

    private String append(String current, String item) {
        return current.isEmpty() ? item : current + "; " + item;
    }
}
