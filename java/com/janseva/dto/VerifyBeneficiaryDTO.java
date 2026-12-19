package com.janseva.dto;

import java.math.BigDecimal;

public class VerifyBeneficiaryDTO {

    private Integer beneficiaryId;
    private String beneficiaryName;
    private String rationCardNo;
    private String cardType;
    private Integer familyCount;
    private String aadhaarStatus;
    private String ekycStatus;
    private String faceStatus;
    private String rationStatus;
    private BigDecimal riceQty;
    private BigDecimal wheatQty;
    private BigDecimal sugarQty;
    private BigDecimal keroseneQty;

    private boolean eligible;
    private boolean alreadyCollected;
    private String denialReason;
    private String collectionMonth;

    public Integer getBeneficiaryId() {
        return beneficiaryId;
    }

    public void setBeneficiaryId(Integer beneficiaryId) {
        this.beneficiaryId = beneficiaryId;
    }

    public String getBeneficiaryName() {
        return beneficiaryName;
    }

    public void setBeneficiaryName(String beneficiaryName) {
        this.beneficiaryName = beneficiaryName;
    }

    public String getRationCardNo() {
        return rationCardNo;
    }

    public void setRationCardNo(String rationCardNo) {
        this.rationCardNo = rationCardNo;
    }

    public String getCardType() {
        return cardType;
    }

    public void setCardType(String cardType) {
        this.cardType = cardType;
    }

    public Integer getFamilyCount() {
        return familyCount;
    }

    public void setFamilyCount(Integer familyCount) {
        this.familyCount = familyCount;
    }

    public String getAadhaarStatus() {
        return aadhaarStatus;
    }

    public void setAadhaarStatus(String aadhaarStatus) {
        this.aadhaarStatus = aadhaarStatus;
    }

    public String getEkycStatus() {
        return ekycStatus;
    }

    public void setEkycStatus(String ekycStatus) {
        this.ekycStatus = ekycStatus;
    }

    public String getFaceStatus() {
        return faceStatus;
    }

    public void setFaceStatus(String faceStatus) {
        this.faceStatus = faceStatus;
    }

    public String getRationStatus() {
        return rationStatus;
    }

    public void setRationStatus(String rationStatus) {
        this.rationStatus = rationStatus;
    }

    public BigDecimal getRiceQty() {
        return riceQty;
    }

    public void setRiceQty(BigDecimal riceQty) {
        this.riceQty = riceQty;
    }

    public BigDecimal getWheatQty() {
        return wheatQty;
    }

    public void setWheatQty(BigDecimal wheatQty) {
        this.wheatQty = wheatQty;
    }

    public BigDecimal getSugarQty() {
        return sugarQty;
    }

    public void setSugarQty(BigDecimal sugarQty) {
        this.sugarQty = sugarQty;
    }

    public BigDecimal getKeroseneQty() {
        return keroseneQty;
    }

    public void setKeroseneQty(BigDecimal keroseneQty) {
        this.keroseneQty = keroseneQty;
    }

    public boolean isEligible() {
        return eligible;
    }

    public void setEligible(boolean eligible) {
        this.eligible = eligible;
    }

    public boolean isAlreadyCollected() {
        return alreadyCollected;
    }

    public void setAlreadyCollected(boolean alreadyCollected) {
        this.alreadyCollected = alreadyCollected;
    }

    public String getDenialReason() {
        return denialReason;
    }

    public void setDenialReason(String denialReason) {
        this.denialReason = denialReason;
    }

    public String getCollectionMonth() {
        return collectionMonth;
    }

    public void setCollectionMonth(String collectionMonth) {
        this.collectionMonth = collectionMonth;
    }
}
