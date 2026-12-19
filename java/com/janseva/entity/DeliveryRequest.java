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
@Table(name = "delivery_requests")
public class DeliveryRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "delivery_id")
    private Integer deliveryId;

    @Column(name = "beneficiary_id")
    private Integer beneficiaryId;

    @Column(name = "ration_card_no", length = 50)
    private String rationCardNo;

    @Column(name = "delivery_person_id")
    private Integer deliveryPersonId;

    @Column(name = "delivery_address", columnDefinition = "MEDIUMTEXT")
    private String deliveryAddress;

    @Column(name = "mobile", length = 15)
    private String mobile;

    @Column(name = "rice_qty", precision = 10, scale = 2)
    private BigDecimal riceQty;

    @Column(name = "wheat_qty", precision = 10, scale = 2)
    private BigDecimal wheatQty;

    @Column(name = "sugar_qty", precision = 10, scale = 2)
    private BigDecimal sugarQty;

    @Column(name = "kerosene_qty", precision = 10, scale = 2)
    private BigDecimal keroseneQty;

    @Column(name = "request_date")
    private LocalDateTime requestDate;

    @Column(name = "status", length = 30)
    private String status;

    @Column(name = "assigned_date")
    private LocalDateTime assignedDate;

    @Column(name = "delivered_date")
    private LocalDateTime deliveredDate;

    // Email OTP delivery confirmation fields. Existing delivery workflow fields remain unchanged.
    @Column(name = "delivery_otp_hash", length = 100)
    private String deliveryOtpHash;

    @Column(name = "delivery_otp_expires_at")
    private LocalDateTime deliveryOtpExpiresAt;

    @Column(name = "delivery_otp_sent_at")
    private LocalDateTime deliveryOtpSentAt;

    @Column(name = "delivery_otp_attempts")
    private Integer deliveryOtpAttempts = 0;

    @Column(name = "delivery_otp_window_started_at")
    private LocalDateTime deliveryOtpWindowStartedAt;

    @Column(name = "delivery_otp_request_count")
    private Integer deliveryOtpRequestCount = 0;

    @Column(name = "delivery_attempt_reason", length = 500)
    private String deliveryAttemptReason;

    @Column(name = "delivery_attempted_date")
    private LocalDateTime deliveryAttemptedDate;

    public Integer getDeliveryId() {
        return deliveryId;
    }

    public void setDeliveryId(Integer deliveryId) {
        this.deliveryId = deliveryId;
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

    public Integer getDeliveryPersonId() {
        return deliveryPersonId;
    }

    public void setDeliveryPersonId(Integer deliveryPersonId) {
        this.deliveryPersonId = deliveryPersonId;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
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

    public LocalDateTime getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(LocalDateTime requestDate) {
        this.requestDate = requestDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getAssignedDate() {
        return assignedDate;
    }

    public void setAssignedDate(LocalDateTime assignedDate) {
        this.assignedDate = assignedDate;
    }

    public LocalDateTime getDeliveredDate() {
        return deliveredDate;
    }

    public void setDeliveredDate(LocalDateTime deliveredDate) {
        this.deliveredDate = deliveredDate;
    }

    public String getDeliveryOtpHash() {
        return deliveryOtpHash;
    }

    public void setDeliveryOtpHash(String deliveryOtpHash) {
        this.deliveryOtpHash = deliveryOtpHash;
    }

    public LocalDateTime getDeliveryOtpExpiresAt() {
        return deliveryOtpExpiresAt;
    }

    public void setDeliveryOtpExpiresAt(LocalDateTime deliveryOtpExpiresAt) {
        this.deliveryOtpExpiresAt = deliveryOtpExpiresAt;
    }

    public LocalDateTime getDeliveryOtpSentAt() {
        return deliveryOtpSentAt;
    }

    public void setDeliveryOtpSentAt(LocalDateTime deliveryOtpSentAt) {
        this.deliveryOtpSentAt = deliveryOtpSentAt;
    }

    public Integer getDeliveryOtpAttempts() {
        return deliveryOtpAttempts == null ? 0 : deliveryOtpAttempts;
    }

    public void setDeliveryOtpAttempts(Integer deliveryOtpAttempts) {
        this.deliveryOtpAttempts = deliveryOtpAttempts;
    }

    public LocalDateTime getDeliveryOtpWindowStartedAt() {
        return deliveryOtpWindowStartedAt;
    }

    public void setDeliveryOtpWindowStartedAt(LocalDateTime deliveryOtpWindowStartedAt) {
        this.deliveryOtpWindowStartedAt = deliveryOtpWindowStartedAt;
    }

    public Integer getDeliveryOtpRequestCount() {
        return deliveryOtpRequestCount == null ? 0 : deliveryOtpRequestCount;
    }

    public void setDeliveryOtpRequestCount(Integer deliveryOtpRequestCount) {
        this.deliveryOtpRequestCount = deliveryOtpRequestCount;
    }

    public String getDeliveryAttemptReason() {
        return deliveryAttemptReason;
    }

    public void setDeliveryAttemptReason(String deliveryAttemptReason) {
        this.deliveryAttemptReason = deliveryAttemptReason;
    }

    public LocalDateTime getDeliveryAttemptedDate() {
        return deliveryAttemptedDate;
    }

    public void setDeliveryAttemptedDate(LocalDateTime deliveryAttemptedDate) {
        this.deliveryAttemptedDate = deliveryAttemptedDate;
    }
}
