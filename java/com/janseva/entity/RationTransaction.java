package com.janseva.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ration_transactions")
public class RationTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "transaction_id")
    private Integer transactionId;

    @Column(name = "beneficiary_id")
    private Integer beneficiaryId;

    @Column(name = "ration_card_no", length = 50)
    private String rationCardNo;

    @Column(name = "rice_qty", precision = 10, scale = 2)
    private BigDecimal riceQty;

    @Column(name = "wheat_qty", precision = 10, scale = 2)
    private BigDecimal wheatQty;

    @Column(name = "sugar_qty", precision = 10, scale = 2)
    private BigDecimal sugarQty;

    @Column(name = "kerosene_qty", precision = 10, scale = 2)
    private BigDecimal keroseneQty;

    @Column(name = "issued_date")
    private LocalDateTime issuedDate;

    @Column(name = "fps_user_id")
    private Integer fpsUserId;

    @Column(name = "collection_month", length = 7)
    private String collectionMonth;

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

    public LocalDateTime getIssuedDate() {
        return issuedDate;
    }

    public void setIssuedDate(LocalDateTime issuedDate) {
        this.issuedDate = issuedDate;
    }

    public Integer getFpsUserId() {
        return fpsUserId;
    }

    public void setFpsUserId(Integer fpsUserId) {
        this.fpsUserId = fpsUserId;
    }

    public String getCollectionMonth() {
        return collectionMonth;
    }

    public void setCollectionMonth(String collectionMonth) {
        this.collectionMonth = collectionMonth;
    }
}
