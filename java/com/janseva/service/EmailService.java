
package com.janseva.service;

import com.janseva.config.MailProperties;
import com.janseva.util.Masking;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class EmailService {

    private static final Logger log =
            LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final MailProperties properties;

    public EmailService(JavaMailSender mailSender,
                        MailProperties properties) {
        this.mailSender = mailSender;
        this.properties = properties;
    }

    // =====================================================
    // 1. RATION ISSUED EMAIL
    // =====================================================

    public void sendRationIssued(
            String to,
            String name,
            String rationCardNo,
            BigDecimal rice,
            BigDecimal wheat,
            BigDecimal sugar,
            BigDecimal kerosene) {

        String subject = "JanSEVA - Ration issued successfully";

        String body =
                "Dear " + safe(name) + ",\n\n" +
                "Your monthly ration has been issued against ration card "
                + safe(rationCardNo) + ".\n\n" +
                "Rice     : " + rice + " kg\n" +
                "Wheat    : " + wheat + " kg\n" +
                "Sugar    : " + sugar + " kg\n" +
                "Kerosene : " + kerosene + " litre\n\n" +
                "JanSEVA Smart Public Distribution System";

        send(to, subject, body);
    }

    // =====================================================
    // 2. DELIVERY OTP EMAIL
    // =====================================================

    public void sendDeliveryOtp(
            String to,
            String name,
            String rationCardNo,
            String otp,
            int expiryMinutes) {

        if (to == null || to.trim().isEmpty()) {
            throw new IllegalStateException(
                    "Beneficiary email address is not available.");
        }

        if (!properties.isEnabled()) {
            throw new IllegalStateException(
                    "Email service is disabled. Configure SMTP first.");
        }

        if (otp == null || otp.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Delivery OTP cannot be empty.");
        }

        String subject =
                "JanSEVA - Delivery confirmation OTP";

        String body =
                "Dear " + safe(name) + ",\n\n" +

                "Your delivery partner has requested confirmation " +
                "for your ration delivery.\n\n" +

                "Ration Card: " + safe(rationCardNo) + "\n\n" +

                "Your delivery confirmation OTP is: " + otp + "\n\n" +

                "This OTP expires in " + expiryMinutes + " minutes.\n\n" +

                "Share this OTP only with the delivery partner " +
                "after receiving your ration.\n\n" +

                "If you have not received your ration, " +
                "do not share this OTP.\n\n" +

                "JanSEVA Smart Public Distribution System";

        try {

            sendMail(to, subject, body);

            log.info(
                    "Delivery confirmation OTP email sent to {}.",
                    Masking.email(to));

        } catch (MailException ex) {

            // Log complete exception details for debugging.
            // Never log the OTP or email message body.
            log.error(
                    "Delivery OTP email failed for {}. SMTP exception: {}",
                    Masking.email(to),
                    ex.getClass().getSimpleName(),
                    ex);

            // Preserve the original exception as the cause.
            throw new IllegalStateException(
                    "Unable to send delivery OTP email. " +
                    "Check the underlying SMTP exception in the console.",
                    ex);
        }
    }

    // =====================================================
    // 3. DELIVERY COMPLETED EMAIL
    // =====================================================

    public void sendDeliveryCompleted(
            String to,
            String name,
            String rationCardNo) {

        String subject =
                "JanSEVA - Home delivery completed";

        String body =
                "Dear " + safe(name) + ",\n\n" +

                "Your home delivery against ration card " +
                safe(rationCardNo) +
                " has been successfully confirmed.\n\n" +

                "Delivery Status: DELIVERED\n\n" +

                "Thank you for using JanSEVA.\n\n" +

                "JanSEVA Smart Public Distribution System";

        send(to, subject, body);
    }

    // =====================================================
    // 4. ACCOUNT APPROVAL / REJECTION EMAIL
    // =====================================================

    public void sendAccountStatus(
            String to,
            String name,
            String role,
            String status) {

        String subject =
                "JanSEVA - Account " + safe(status).toLowerCase();

        String body =
                "Dear " + safe(name) + ",\n\n" +

                "Your " + safe(role) +
                " account status is now: " + safe(status) + ".\n\n" +

                "JanSEVA Smart Public Distribution System";

        send(to, subject, body);
    }

    // =====================================================
    // 5. COMMON EMAIL SENDING METHOD
    // =====================================================

    private void send(
            String to,
            String subject,
            String body) {

        if (to == null || to.trim().isEmpty()) {
            log.warn("Email skipped because recipient address is empty.");
            return;
        }

        if (!properties.isEnabled()) {
            log.info(
                    "Email disabled. Notification skipped for {}.",
                    Masking.email(to));
            return;
        }

        try {

            sendMail(to, subject, body);

            log.info(
                    "Email notification successfully sent to {}.",
                    Masking.email(to));

        } catch (MailException ex) {

            // Informational emails must not interrupt the main workflow.
            log.error(
                    "Notification email failed for {}. SMTP exception: {}",
                    Masking.email(to),
                    ex.getClass().getSimpleName(),
                    ex);
        }
    }

    // =====================================================
    // 6. ACTUAL SMTP SENDING
    // =====================================================

    private void sendMail(
            String to,
            String subject,
            String body) {

        if (properties.getFrom() == null ||
                properties.getFrom().trim().isEmpty()) {

            throw new IllegalStateException(
                    "Sender email address is not configured.");
        }

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(properties.getFrom());
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);

        mailSender.send(message);
    }

    // =====================================================
    // 7. NULL-SAFE STRING METHOD
    // =====================================================

    private String safe(String value) {
        return value == null ? "Citizen" : value;
    }
}
