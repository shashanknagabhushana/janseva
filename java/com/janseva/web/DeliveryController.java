package com.janseva.web;

import com.janseva.entity.Role;
import com.janseva.exception.BusinessException;
import com.janseva.security.RequireRole;
import com.janseva.service.DeliveryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;

@Controller
@RequireRole(Role.DELIVERY)
public class DeliveryController {

    private final DeliveryService deliveryService;

    public DeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @GetMapping({"/delivery/dashboard", "/delivery_dashboard.jsp"})
    public String dashboard(HttpSession session, Model model) {
        model.addAttribute("username", SessionSupport.displayName(session));
        model.addAttribute("assignedCount", deliveryService.assignedCount());
        model.addAttribute("deliveredCount", deliveryService.deliveredCount());
        return "delivery_dashboard";
    }

    @GetMapping({"/delivery/assigned", "/ViewAssignedDeliveriesServlet", "/assignedDeliveries.jsp"})
    public String assigned(HttpSession session, Model model) {
        model.addAttribute("deliveryList",
                deliveryService.assignedFor(SessionSupport.userId(session)));
        return "assignedDeliveries";
    }

    @RequestMapping(value = {"/delivery/assigned/deliver", "/MarkDeliveredServlet"},
            method = {RequestMethod.GET, RequestMethod.POST})
    public String legacyMarkDelivered(RedirectAttributes redirectAttributes) {
        // Preserve the old URL for compatibility, but never allow direct delivery completion.
        redirectAttributes.addFlashAttribute("message",
                "Direct delivery completion is disabled. Request and verify the beneficiary email OTP.");
        return "redirect:/delivery/assigned";
    }

    @RequestMapping(value = "/delivery/assigned/request-otp", method = RequestMethod.POST)
    public String requestDeliveryOtp(@RequestParam(name = "id") Integer id,
                                     HttpSession session,
                                     RedirectAttributes redirectAttributes) {
        try {
            String maskedEmail = deliveryService.requestDeliveryOtp(
                    id, SessionSupport.userId(session));
            redirectAttributes.addFlashAttribute("success",
                    "Delivery OTP sent to beneficiary email " + maskedEmail + ".");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
        }
        return "redirect:/delivery/assigned";
    }

    @RequestMapping(value = "/delivery/assigned/verify-otp", method = RequestMethod.POST)
    public String verifyDeliveryOtp(@RequestParam(name = "id") Integer id,
                                    @RequestParam(name = "otp") String otp,
                                    HttpSession session,
                                    RedirectAttributes redirectAttributes) {
        try {
            boolean verified = deliveryService.verifyDeliveryOtp(
                    id, SessionSupport.userId(session), otp);
            if (verified) {
                redirectAttributes.addFlashAttribute("success",
                        "Beneficiary OTP verified. Delivery completed successfully.");
            } else {
                redirectAttributes.addFlashAttribute("message",
                        "Invalid or expired OTP. Check the code or request a new OTP after the resend cooldown.");
            }
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
        }
        return "redirect:/delivery/assigned";
    }

    @RequestMapping(value = "/delivery/assigned/attempt", method = RequestMethod.POST)
    public String recordDeliveryAttempt(@RequestParam(name = "id") Integer id,
                                        @RequestParam(name = "reason") String reason,
                                        HttpSession session,
                                        RedirectAttributes redirectAttributes) {
        try {
            deliveryService.recordDeliveryAttempt(
                    id, SessionSupport.userId(session), reason);
            redirectAttributes.addFlashAttribute("success",
                    "Delivery attempt recorded. The order has not been marked delivered.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
        }
        return "redirect:/delivery/assigned";
    }

    @GetMapping({"/delivery/history", "/ViewDeliveryHistoryServlet", "/deliveryHistory.jsp"})
    public String history(HttpSession session, Model model) {
        model.addAttribute("deliveryList",
                deliveryService.historyFor(SessionSupport.userId(session)));
        return "deliveryHistory";
    }
}
