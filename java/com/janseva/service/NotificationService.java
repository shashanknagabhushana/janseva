
package com.janseva.service;

import com.janseva.entity.BeneficiaryNotification;
import com.janseva.repository.BeneficiaryNotificationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {

    private final BeneficiaryNotificationRepository repository;

    public NotificationService(BeneficiaryNotificationRepository repository) {
        this.repository = repository;
    }

    // Send notification to beneficiary
    @Transactional
    public void notifyBeneficiary(Integer beneficiaryId, String title,
                                  String message, String type) {

        if (beneficiaryId == null) {
            return;
        }

        BeneficiaryNotification notification = new BeneficiaryNotification();

        notification.setBeneficiaryId(beneficiaryId);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setNotificationType(type);
        notification.setCreatedAt(LocalDateTime.now());

        // 0 = Unread
        notification.setReadStatus((byte) 0);

        repository.save(notification);
    }

    // Get latest 20 notifications
    @Transactional(readOnly = true)
    public List<BeneficiaryNotification> latest(Integer beneficiaryId) {
        return repository.findTop20ByBeneficiaryIdOrderByCreatedAtDesc(
                beneficiaryId);
    }

    // Get all notifications
    @Transactional(readOnly = true)
    public List<BeneficiaryNotification> all(Integer beneficiaryId) {
        return repository.findByBeneficiaryIdOrderByCreatedAtDesc(
                beneficiaryId);
    }

    // Count unread notifications
    @Transactional(readOnly = true)
    public long unreadCount(Integer beneficiaryId) {

        // 0 = Unread
        return repository.countByBeneficiaryIdAndReadStatus(
                beneficiaryId, (byte) 0);
    }

    // Mark all notifications as read
    @Transactional
    public void markAllRead(Integer beneficiaryId) {

        List<BeneficiaryNotification> notifications =
                repository.findByBeneficiaryIdOrderByCreatedAtDesc(
                        beneficiaryId);

        for (BeneficiaryNotification notification : notifications) {

            // 1 = Read
            notification.setReadStatus((byte) 1);
        }

        repository.saveAll(notifications);
    }
}
