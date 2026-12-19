package com.janseva.web;

import com.janseva.config.AdminProperties;
import com.janseva.dto.UserDTO;
import com.janseva.entity.Beneficiary;
import com.janseva.entity.Role;
import com.janseva.entity.User;
import com.janseva.exception.BusinessException;
import com.janseva.service.BeneficiaryService;
import com.janseva.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;

@Controller
public class AuthController {

    private final UserService userService;
    private final BeneficiaryService beneficiaryService;
    private final AdminProperties adminProperties;

    public AuthController(UserService userService,
                          BeneficiaryService beneficiaryService,
                          AdminProperties adminProperties) {
        this.userService = userService;
        this.beneficiaryService = beneficiaryService;
        this.adminProperties = adminProperties;
    }

    @GetMapping({"/", "/index.jsp"})
    public String home() {
        return "index";
    }

    @GetMapping({"/login", "/login.jsp"})
    public String login(@RequestParam(name = "msg", required = false) String msg, Model model) {
        model.addAttribute("msg", msg);
        return "login";
    }

    @GetMapping({"/register", "/register.jsp"})
    public String registerForm() {
        return "register";
    }

    @GetMapping({"/fps/login", "/fpsLogin.jsp"})
    public String fpsLogin(@RequestParam(name = "msg", required = false) String msg, Model model) {
        model.addAttribute("msg", msg);
        return "fpsLogin";
    }

    @GetMapping({"/delivery/login", "/deliveryLogin.jsp"})
    public String deliveryLogin(@RequestParam(name = "msg", required = false) String msg, Model model) {
        model.addAttribute("msg", msg);
        return "deliveryLogin";
    }

    @GetMapping({"/admin/login", "/adminLogin.jsp"})
    public String adminLogin(@RequestParam(name = "msg", required = false) String msg, Model model) {
        model.addAttribute("msg", msg);
        return "adminLogin";
    }


    @PostMapping({"/register", "/RegisterServlet"})
    public String register(@RequestParam(name = "name") String name,
                           @RequestParam(name = "email") String email,
                           @RequestParam(name = "mobile") String mobile,
                           @RequestParam(name = "password") String password,
                           @RequestParam(name = "role") String role,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        try {
            validateRegistration(name, email, mobile, password);
            UserDTO dto = new UserDTO();
            dto.setFullName(name);
            dto.setEmail(email);
            dto.setMobile(mobile);
            dto.setPassword(password);
            dto.setRole(role);
            userService.register(dto);

            // No email/OTP is sent during beneficiary registration.
            // Every self-registered account stays PENDING until an administrator approves it.
            redirectAttributes.addFlashAttribute("success",
                    "Registration successful. Your account is pending administrator approval. "
                    + "You can log in after the administrator approves your registration.");
            return "redirect:/register";
        } catch (BusinessException ex) {
            model.addAttribute("message", ex.getMessage());
            return "register";
        }
    }

    @PostMapping({"/login", "/LoginServlet"})
    public String login(@RequestParam(name = "email") String email,
                        @RequestParam(name = "password") String password,
                        @RequestParam(name = "role", required = false) String role,
                        HttpServletRequest request,
                        RedirectAttributes redirectAttributes) {
        String requestedRole = role == null || role.trim().isEmpty()
                ? Role.BENEFICIARY.name() : role.trim().toUpperCase(Locale.ROOT);
        try {
            Role target = Role.valueOf(requestedRole);
            if (target == Role.ADMIN) {
                throw new BusinessException("Please use the administrator login page.");
            }
            User user = userService.authenticate(email, password, target);

            HttpSession session = request.getSession();
            request.changeSessionId();
            session.setAttribute(SessionSupport.USER_ID, user.getUserId());
            session.setAttribute(SessionSupport.ROLE, user.getRole().name());
            session.setAttribute(SessionSupport.USER_NAME, user.getFullName());
            session.setAttribute(SessionSupport.FULL_NAME, user.getFullName());

            if (user.getRole() == Role.BENEFICIARY) {
                Beneficiary beneficiary = beneficiaryService.requireByUserId(user.getUserId());
                session.setAttribute(SessionSupport.BENEFICIARY_ID, beneficiary.getBeneficiaryId());
                return "redirect:/beneficiary/dashboard";
            }
            if (user.getRole() == Role.FPS) {
                return "redirect:/fps/dashboard";
            }
            if (user.getRole() == Role.DELIVERY) {
                return "redirect:/delivery/dashboard";
            }
            return "redirect:/login?msg=Unsupported+account+type";
        } catch (BusinessException ex) {
            redirectAttributes.addAttribute("msg", ex.getMessage());
            if (Role.DELIVERY.name().equalsIgnoreCase(requestedRole)) {
                return "redirect:/delivery/login";
            }
            if (Role.FPS.name().equalsIgnoreCase(requestedRole)) {
                return "redirect:/fps/login";
            }
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addAttribute("msg", "Invalid role selected.");
            return "redirect:/login";
        }
    }

    @PostMapping({"/admin/login", "/AdminLoginServlet"})
    public String adminLogin(@RequestParam(name = "email") String email,
                             @RequestParam(name = "password") String password,
                             HttpServletRequest request,
                             RedirectAttributes redirectAttributes) {
        String configuredEmail = adminProperties.getEmail();
        String configuredPassword = adminProperties.getPassword();
        boolean matches = configuredEmail != null && configuredPassword != null
                && constantTimeEquals(configuredEmail.trim().toLowerCase(Locale.ROOT),
                        email == null ? "" : email.trim().toLowerCase(Locale.ROOT))
                && constantTimeEquals(configuredPassword, password == null ? "" : password);
        if (!matches) {
            redirectAttributes.addAttribute("msg", "Invalid administrator credentials.");
            return "redirect:/admin/login";
        }

        HttpSession session = request.getSession();
        request.changeSessionId();
        session.setAttribute(SessionSupport.ADMIN, configuredEmail);
        session.setAttribute(SessionSupport.ADMIN_NAME, adminProperties.getName());
        session.setAttribute(SessionSupport.ROLE, Role.ADMIN.name());
        return "redirect:/admin/dashboard";
    }

    @RequestMapping({"/logout", "/LogoutServlet"})
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/?msg=loggedout";
    }

    private void validateRegistration(String name, String email, String mobile, String password) {
        if (name == null || !name.trim().matches("[A-Za-z ]{3,30}")) {
            throw new BusinessException("Please enter a valid full name (3-30 letters).");
        }
        if (email == null || !email.trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new BusinessException("Please enter a valid email address.");
        }
        if (mobile == null || !mobile.trim().matches("[6-9][0-9]{9}")) {
            throw new BusinessException("Please enter a valid 10 digit Indian mobile number.");
        }
        if (password == null || !password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&]).{8,}$")) {
            throw new BusinessException("Password must contain upper case, lower case, a number "
                    + "and a special character, and be at least 8 characters long.");
        }
    }

    private boolean constantTimeEquals(String left, String right) {
        return MessageDigest.isEqual(left.getBytes(StandardCharsets.UTF_8),
                right.getBytes(StandardCharsets.UTF_8));
    }
}
