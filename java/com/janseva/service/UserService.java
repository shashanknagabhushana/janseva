package com.janseva.service;

import com.janseva.dto.UserDTO;
import com.janseva.entity.Beneficiary;
import com.janseva.entity.FpsDealer;
import com.janseva.entity.Role;
import com.janseva.entity.User;
import com.janseva.entity.UserStatus;
import com.janseva.event.AccountStatusEvent;
import com.janseva.exception.BusinessException;
import com.janseva.repository.BeneficiaryRepository;
import com.janseva.repository.FpsDealerRepository;
import com.janseva.repository.UserRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BeneficiaryRepository beneficiaryRepository;
    private final FpsDealerRepository fpsDealerRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final NotificationService notificationService;

    public UserService(UserRepository userRepository,
                       BeneficiaryRepository beneficiaryRepository,
                       FpsDealerRepository fpsDealerRepository,
                       ApplicationEventPublisher eventPublisher,
                       NotificationService notificationService) {
        this.userRepository = userRepository;
        this.beneficiaryRepository = beneficiaryRepository;
        this.fpsDealerRepository = fpsDealerRepository;
        this.eventPublisher = eventPublisher;
        this.notificationService = notificationService;
    }

    @Transactional
    public User register(UserDTO dto) {
        String email = normalize(dto.getEmail());
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new BusinessException("An account with this email address already exists.");
        }

        Role role = parseRole(dto.getRole());
        if (role == Role.ADMIN) {
            throw new BusinessException("Administrator accounts cannot be self-registered.");
        }

        User user = new User();
        user.setFullName(dto.getFullName().trim());
        user.setEmail(email);
        user.setMobile(dto.getMobile() == null ? null : dto.getMobile().trim());
        // Requested project behavior: store the password exactly as entered (plain text).
        // WARNING: plaintext password storage is unsafe and must not be used in production.
        user.setPassword(dto.getPassword());
        user.setRole(role);
        user.setStatus(UserStatus.PENDING);
        user.setCreatedAt(LocalDateTime.now());
        user = userRepository.save(user);

        if (role == Role.BENEFICIARY) {
            Beneficiary beneficiary = new Beneficiary();
            beneficiary.setUserId(user.getUserId());
            beneficiary = beneficiaryRepository.save(beneficiary);
            notificationService.notifyBeneficiary(beneficiary.getBeneficiaryId(),
                    "Registration submitted",
                    "Your beneficiary registration was submitted successfully. Your account is pending administrator approval. You can log in after the administrator approves your account.",
                    "ACCOUNT");
        } else if (role == Role.FPS) {
            FpsDealer dealer = new FpsDealer();
            dealer.setUserId(user.getUserId());
            dealer.setShopName(user.getFullName() + " FPS");
            fpsDealerRepository.save(dealer);
        }
        return user;
    }

    @Transactional
    public User authenticate(String email, String rawPassword, Role requestedRole) {
        Optional<User> optional = userRepository.findByEmailIgnoreCaseAndRole(normalize(email), requestedRole);
        if (!optional.isPresent()) {
            throw new BusinessException("Invalid credentials.");
        }

        User user = optional.get();
        if (user.getStatus() == UserStatus.PENDING) {
            throw new BusinessException("Your account is awaiting administrator approval.");
        }
        if (user.getStatus() == UserStatus.REJECTED) {
            throw new BusinessException("Your account has been rejected. Please contact the administrator.");
        }

        String stored = user.getPassword();
        if (stored == null) {
            throw new BusinessException("Invalid credentials.");
        }

        // Requested project behavior: compare against the plain-text value stored in DB.
        // Existing BCrypt hashes cannot be converted back to their original passwords;
        // affected accounts must reset their passwords before using this version.
        if (!constantTimeEquals(stored, rawPassword)) {
            throw new BusinessException("Invalid credentials.");
        }
        return user;
    }

    @Transactional
    public User approveUser(String email) {
        User user = requireByEmail(email);
        if (user.getStatus() == UserStatus.APPROVED) {
            return user;
        }
        user.setStatus(UserStatus.APPROVED);
        userRepository.save(user);
        notifyBeneficiaryAccountStatus(user, "APPROVED");
        eventPublisher.publishEvent(new AccountStatusEvent(user.getEmail(), user.getFullName(),
                user.getRole().name(), "APPROVED"));
        return user;
    }

    @Transactional
    public User rejectUser(String email) {
        User user = requireByEmail(email);
        user.setStatus(UserStatus.REJECTED);
        userRepository.save(user);
        notifyBeneficiaryAccountStatus(user, "REJECTED");
        eventPublisher.publishEvent(new AccountStatusEvent(user.getEmail(), user.getFullName(),
                user.getRole().name(), "REJECTED"));
        return user;
    }



    private void notifyBeneficiaryAccountStatus(User user, String status) {
        if (user.getRole() == Role.BENEFICIARY) {
            beneficiaryRepository.findFirstByUserId(user.getUserId()).ifPresent(beneficiary -> {
                String message = "APPROVED".equals(status)
                        ? "Your beneficiary account has been approved by the administrator. You can now log in and complete your family details, Aadhaar submission and e-KYC verification."
                        : "Your beneficiary account has been rejected by the administrator. Please contact the JanSEVA administrator for details.";
                notificationService.notifyBeneficiary(beneficiary.getBeneficiaryId(),
                        "Beneficiary account " + status.toLowerCase(), message, "ACCOUNT");
            });
        }
    }

    @Transactional(readOnly = true)
    public User requireById(Integer userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("User account not found."));
    }

    @Transactional(readOnly = true)
    public User requireByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(normalize(email))
                .orElseThrow(() -> new BusinessException("User account not found."));
    }

    @Transactional(readOnly = true)
    public Optional<User> findById(Integer userId) {
        return userRepository.findById(userId);
    }

    @Transactional(readOnly = true)
    public String displayName(Integer userId) {
        return userRepository.findById(userId).map(User::getFullName).orElse("Unknown user");
    }

    @Transactional(readOnly = true)
    public List<User> pendingUsers(Role role) {
        return userRepository.findByRoleAndStatusOrderByCreatedAtAsc(role, UserStatus.PENDING);
    }

    @Transactional(readOnly = true)
    public List<User> approvedUsers(Role role) {
        return userRepository.findByRoleAndStatusOrderByCreatedAtAsc(role, UserStatus.APPROVED);
    }

    @Transactional(readOnly = true)
    public long count(Role role, UserStatus status) {
        return userRepository.countByRoleAndStatus(role, status);
    }

    @Transactional(readOnly = true)
    public boolean emailExists(String email) {
        return userRepository.existsByEmailIgnoreCase(normalize(email));
    }

    private Role parseRole(String value) {
        if (value == null) {
            throw new BusinessException("Please select an account type.");
        }
        try {
            return Role.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new BusinessException("Unknown account type.");
        }
    }


    private boolean constantTimeEquals(String left, String right) {
        if (left == null || right == null) {
            return false;
        }
        return MessageDigest.isEqual(left.getBytes(StandardCharsets.UTF_8),
                right.getBytes(StandardCharsets.UTF_8));
    }

    private String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
