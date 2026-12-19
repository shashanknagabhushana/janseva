package com.janseva.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "beneficiary_notifications")
public class BeneficiaryNotification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "notification_id")
    private Integer notificationId;

    @Column(name = "beneficiary_id", nullable = false)
    private Integer beneficiaryId;

    @Column(name = "title", nullable = false, length = 120)
    private String title;

    @Column(name = "message", nullable = false, length = 1000)
    private String message;

    @Column(name = "notification_type", length = 30)
    private String notificationType;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "read_status", nullable = false)
private Byte readStatus = 0;

    public Integer getNotificationId() { return notificationId; }
    public void setNotificationId(Integer notificationId) { this.notificationId = notificationId; }
    public Integer getBeneficiaryId() { return beneficiaryId; }
    public void setBeneficiaryId(Integer beneficiaryId) { this.beneficiaryId = beneficiaryId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getNotificationType() { return notificationType; }
    public void setNotificationType(String notificationType) { this.notificationType = notificationType; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public Byte getReadStatus() {
    return readStatus;
}

public void setReadStatus(Byte readStatus) {
    this.readStatus = readStatus;
}
}
