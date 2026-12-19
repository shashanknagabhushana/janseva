package com.janseva.dto;

public class SlotBookingDTO {

    private Integer bookingId;
    private Integer beneficiaryId;
    private Integer fpsUserId;
    private String bookingDate;
    private String timeSlot;
    private String status;
    private String beneficiaryName;
    private String fpsName;
    private String rationCardNo;

    public Integer getBookingId() {
        return bookingId;
    }

    public void setBookingId(Integer bookingId) {
        this.bookingId = bookingId;
    }

    public Integer getBeneficiaryId() {
        return beneficiaryId;
    }

    public void setBeneficiaryId(Integer beneficiaryId) {
        this.beneficiaryId = beneficiaryId;
    }

    public Integer getFpsUserId() {
        return fpsUserId;
    }

    public void setFpsUserId(Integer fpsUserId) {
        this.fpsUserId = fpsUserId;
    }

    public String getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(String bookingDate) {
        this.bookingDate = bookingDate;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getBeneficiaryName() {
        return beneficiaryName;
    }

    public void setBeneficiaryName(String beneficiaryName) {
        this.beneficiaryName = beneficiaryName;
    }

    public String getFpsName() {
        return fpsName;
    }

    public void setFpsName(String fpsName) {
        this.fpsName = fpsName;
    }

    public String getRationCardNo() {
        return rationCardNo;
    }

    public void setRationCardNo(String rationCardNo) {
        this.rationCardNo = rationCardNo;
    }
}
