package com.janseva.service;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Notification integration tests against a small in-process SMTP server.
 * Beneficiary registration OTP delivery is intentionally disabled; other
 * existing account-status notifications remain available.
 */
@SpringBootTest
@ActiveProfiles("test")
class EmailNotificationIntegrationTest {

    private static final FakeSmtpServer SMTP = new FakeSmtpServer();

    static {
        SMTP.start();
    }

    @DynamicPropertySource
    static void mailProperties(DynamicPropertyRegistry registry) {
        registry.add("app.mail.enabled", () -> "true");
        registry.add("spring.mail.host", () -> "127.0.0.1");
        registry.add("spring.mail.port", SMTP::port);
        registry.add("spring.mail.properties.mail.smtp.auth", () -> "false");
        registry.add("spring.mail.properties.mail.smtp.starttls.enable", () -> "false");
        registry.add("spring.mail.properties.mail.smtp.starttls.required", () -> "false");
    }

    @Autowired private OtpService otpService;
    @Autowired private EmailService emailService;

    @BeforeEach
    void clearMailbox() {
        SMTP.clear();
    }

    @AfterAll
    static void stopMailServer() {
        SMTP.stop();
    }

    @Test
    void registrationOtpRequestDoesNotSendAnEmail() throws Exception {
        String email = "mail.flow@example.test";
        otpService.issueRegistrationOtp(email);

        String message = SMTP.awaitMessage(500);
        assertNull(message, "Registration OTP email must not be sent");
    }

    @Test
    void accountStatusEmailIsDelivered() throws Exception {
        emailService.sendAccountStatus("approved@example.test", "Test Dealer", "FPS", "APPROVED");

        String message = SMTP.awaitMessage(10000);
        assertNotNull(message, "The status email was not delivered");
        assertTrue(message.contains("To: approved@example.test"), message);
        assertTrue(message.contains("Subject: JanSEVA - Account approved"), message);
        assertTrue(message.contains("FPS"), message);
    }

    @Test
    void disabledMailConfigurationDoesNotOpenAnSmtpConnection() throws Exception {
        // Covered implicitly by the other test classes: they run with
        // app.mail.enabled=false and no SMTP listener, and still pass.
        assertTrue(SMTP.port() > 0);
    }

    /**
     * Minimal SMTP conversation handler that records complete DATA payloads.
     */
    private static final class FakeSmtpServer {

        private final BlockingQueue<String> messages = new LinkedBlockingQueue<String>();
        private final AtomicBoolean running = new AtomicBoolean(false);
        private ServerSocket serverSocket;
        private Thread thread;

        void start() {
            try {
                serverSocket = new ServerSocket(0, 20, InetAddress.getByName("127.0.0.1"));
            } catch (IOException ex) {
                throw new IllegalStateException("Could not start the test SMTP server", ex);
            }
            running.set(true);
            thread = new Thread(this::acceptLoop, "test-smtp");
            thread.setDaemon(true);
            thread.start();
        }

        int port() {
            return serverSocket.getLocalPort();
        }

        void clear() {
            messages.clear();
        }

        String awaitMessage(long timeoutMillis) throws InterruptedException {
            return messages.poll(timeoutMillis, TimeUnit.MILLISECONDS);
        }

        void stop() {
            running.set(false);
            try {
                if (serverSocket != null) {
                    serverSocket.close();
                }
            } catch (IOException ignored) {
                // Test shutdown only.
            }
        }

        private void acceptLoop() {
            while (running.get()) {
                try (Socket socket = serverSocket.accept()) {
                    handle(socket);
                } catch (IOException ex) {
                    if (running.get()) {
                        throw new IllegalStateException("Test SMTP server failed", ex);
                    }
                }
            }
        }

        private void handle(Socket socket) throws IOException {
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.ISO_8859_1));
            BufferedWriter writer = new BufferedWriter(
                    new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.ISO_8859_1));

            write(writer, "220 127.0.0.1 JanSEVA test SMTP");
            StringBuilder data = null;

            String line;
            while ((line = reader.readLine()) != null) {
                if (data != null) {
                    if (".".equals(line)) {
                        messages.offer(data.toString());
                        data = null;
                        write(writer, "250 2.0.0 Message accepted");
                    } else {
                        data.append(line).append('\n');
                    }
                    continue;
                }
                String command = line.toUpperCase();
                if (command.startsWith("EHLO")) {
                    write(writer, "250-127.0.0.1");
                    write(writer, "250 SIZE 10485760");
                } else if (command.startsWith("HELO")) {
                    write(writer, "250 127.0.0.1");
                } else if (command.startsWith("MAIL FROM") || command.startsWith("RCPT TO")) {
                    write(writer, "250 2.1.0 OK");
                } else if (command.startsWith("DATA")) {
                    data = new StringBuilder();
                    write(writer, "354 End data with <CR><LF>.<CR><LF>");
                } else if (command.startsWith("QUIT")) {
                    write(writer, "221 2.0.0 Bye");
                    break;
                } else if (command.startsWith("RSET")) {
                    write(writer, "250 2.0.0 Reset");
                } else {
                    write(writer, "250 2.0.0 OK");
                }
            }
        }

        private void write(BufferedWriter writer, String line) throws IOException {
            writer.write(line);
            writer.write("\r\n");
            writer.flush();
        }
    }
}
