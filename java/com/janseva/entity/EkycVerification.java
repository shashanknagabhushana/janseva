package com.janseva.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "ekyc_verification")
public class EkycVerification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ekyc_id")
    private Integer ekycId;

    @Column(name = "beneficiary_id", nullable = false)
    private Integer beneficiaryId;

    @Column(name = "photo_file", length = 255)
    private String photoFile;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private VerificationStatus status;

    @Column(name = "submitted_date")
    private LocalDateTime submittedDate;

    @Column(name = "verified_date")
    private LocalDateTime verifiedDate;

    public Integer getEkycId() {
        return ekycId;
    }

    public void setEkycId(Integer ekycId) {
        this.ekycId = ekycId;
    }

    public Integer getBeneficiaryId() {
        return beneficiaryId;
    }

    public void setBeneficiaryId(Integer beneficiaryId) {
        this.beneficiaryId = beneficiaryId;
    }

    public String getPhotoFile() {
        return photoFile;
    }

    public void setPhotoFile(String photoFile) {
        this.photoFile = photoFile;
    }

    public VerificationStatus getStatus() {
        return status;
    }

    public void setStatus(VerificationStatus status) {
        this.status = status;
    }

    public LocalDateTime getSubmittedDate() {
        return submittedDate;
    }

    public void setSubmittedDate(LocalDateTime submittedDate) {
        this.submittedDate = submittedDate;
    }

    public LocalDateTime getVerifiedDate() {
        return verifiedDate;
    }

    public void setVerifiedDate(LocalDateTime verifiedDate) {
        this.verifiedDate = verifiedDate;
    }
}
