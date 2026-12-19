package com.janseva.dto;

import java.math.BigDecimal;

public class RationTransactionDTO {

    private Integer transactionId;
    private Integer beneficiaryId;
    private String rationCardNo;
    private BigDecimal riceQty;
    private BigDecimal wheatQty;
    private BigDecimal sugarQty;
    private BigDecimal keroseneQty;
    private String issuedDate;
    private String collectionMonth;
    private Integer fpsUserId;
    private String beneficiaryName;

    public Integer getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(Integer transactionId) {
        this.transactionId = transactionId;
    }

    public Integer getBeneficiaryId() {
        return beneficiaryId;
    }

    public void setBeneficiaryId(Integer beneficiaryId) {
        this.beneficiaryId = beneficiaryId;
    }

    public String getRationCardNo() {
        return rationCardNo;
    }

    public void setRationCardNo(String rationCardNo) {
        this.rationCardNo = rationCardNo;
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

    public String getIssuedDate() {
        return issuedDate;
    }

    public void setIssuedDate(String issuedDate) {
        this.issuedDate = issuedDate;
    }

    public String getCollectionMonth() {
        return collectionMonth;
    }

    public void setCollectionMonth(String collectionMonth) {
        this.collectionMonth = collectionMonth;
    }

    public Integer getFpsUserId() {
        return fpsUserId;
    }

    public void setFpsUserId(Integer fpsUserId) {
        this.fpsUserId = fpsUserId;
    }

    public String getBeneficiaryName() {
        return beneficiaryName;
    }

    public void setBeneficiaryName(String beneficiaryName) {
        this.beneficiaryName = beneficiaryName;
    }
}
