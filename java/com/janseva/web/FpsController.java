package com.janseva.web;

import com.janseva.dto.DeliveryDTO;
import com.janseva.dto.IssueOutcome;
import com.janseva.dto.StockDTO;
import com.janseva.dto.VerifyBeneficiaryDTO;
import com.janseva.entity.Role;
import com.janseva.exception.BusinessException;
import com.janseva.security.RequireRole;
import com.janseva.service.DeliveryService;
import com.janseva.service.RationService;
import com.janseva.service.SlotService;
import com.janseva.service.StockService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.List;

@Controller
@RequireRole(Role.FPS)
public class FpsController {

    private final StockService stockService;
    private final SlotService slotService;
    private final RationService rationService;
    private final DeliveryService deliveryService;

    public FpsController(StockService stockService,
                         SlotService slotService,
                         RationService rationService,
                         DeliveryService deliveryService) {
        this.stockService = stockService;
        this.slotService = slotService;
        this.rationService = rationService;
        this.deliveryService = deliveryService;
    }

    @GetMapping({"/fps/dashboard", "/fps_dashboard.jsp"})
    public String dashboard(HttpSession session, Model model) {
        model.addAttribute("username", SessionSupport.displayName(session));
        return "fps_dashboard";
    }

    // ----------------------------------------------------------------- stock

    @GetMapping({"/fps/stock/add", "/addStock.jsp"})
    public String addStockForm() {
        return "addStock";
    }

    @PostMapping({"/fps/stock", "/AddStockServlet"})
    public String addStock(@RequestParam(name = "riceQty") BigDecimal riceQty,
                           @RequestParam(name = "wheatQty") BigDecimal wheatQty,
                           @RequestParam(name = "sugarQty") BigDecimal sugarQty,
                           @RequestParam(name = "keroseneQty") BigDecimal keroseneQty,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        try {
            stockService.addStock(SessionSupport.userId(session), riceQty, wheatQty,
                    sugarQty, keroseneQty);
            redirectAttributes.addFlashAttribute("success", "Stock updated successfully.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
        }
        return "redirect:/fps/stock";
    }

    @GetMapping({"/fps/stock", "/ViewStockServlet", "/viewStock.jsp"})
    public String viewStock(HttpSession session, Model model) {
        model.addAttribute("stock", stockService.getStock(SessionSupport.userId(session)));
        return "viewStock";
    }

    // -------------------------------------------------------------- bookings

    @GetMapping({"/fps/bookings", "/ViewFPSBookingsServlet", "/viewBookings.jsp"})
    public String bookings(HttpSession session, Model model) {
        model.addAttribute("bookings", slotService.forFps(SessionSupport.userId(session)));
        return "viewBookings";
    }

    @RequestMapping(value = {"/fps/bookings/approve", "/ApproveSlotServlet"}, method = {RequestMethod.GET, RequestMethod.POST})
    public String approveBooking(@RequestParam(name = "id") Integer id,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        try {
            slotService.approve(id, SessionSupport.userId(session));
            redirectAttributes.addFlashAttribute("success", "Slot booking approved.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
        }
        return "redirect:/fps/bookings";
    }

    @RequestMapping(value = {"/fps/bookings/reject", "/RejectSlotServlet"}, method = {RequestMethod.GET, RequestMethod.POST})
    public String rejectBooking(@RequestParam(name = "id") Integer id,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        try {
            slotService.reject(id, SessionSupport.userId(session));
            redirectAttributes.addFlashAttribute("success", "Slot booking rejected.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
        }
        return "redirect:/fps/bookings";
    }

    // ----------------------------------------------------------- verification

    @GetMapping({"/fps/beneficiary", "/VerifyBeneficiaryServlet", "/verifyBeneficiary.jsp"})
    public String verifyBeneficiary(@RequestParam(name = "beneficiaryId") Integer beneficiaryId,
                                    HttpSession session,
                                    Model model,
                                    RedirectAttributes redirectAttributes) {
        try {
            VerifyBeneficiaryDTO beneficiary = rationService.assess(beneficiaryId,
                    SessionSupport.userId(session));
            model.addAttribute("beneficiary", beneficiary);
            return "verifyBeneficiary";
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
            return "redirect:/fps/bookings";
        }
    }

    @RequestMapping(value = {"/fps/issue", "/IssueRationServlet"}, method = RequestMethod.GET)
    public String issueRation(@RequestParam(name = "beneficiaryId") Integer beneficiaryId,
                              @RequestParam(name = "deliveryMode", defaultValue = "FPS") String deliveryMode,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        try {
            IssueOutcome outcome = rationService.issue(beneficiaryId,
                    SessionSupport.userId(session), deliveryMode);
            switch (outcome.getStatus()) {
                case SUCCESS:
                    redirectAttributes.addAttribute("transactionId", outcome.getTransactionId());
                    return "redirect:/fps/issue/success";
                case ALREADY_COLLECTED:
                    return "redirect:/fps/issue/already-collected";
                case INSUFFICIENT_STOCK:
                case NOT_ELIGIBLE:
                case ERROR:
                default:
                    redirectAttributes.addAttribute("message", outcome.getMessage());
                    return "redirect:/fps/issue/failed";
            }
        } catch (BusinessException ex) {
            redirectAttributes.addAttribute("message", ex.getMessage());
            return "redirect:/fps/issue/failed";
        }
    }

    @GetMapping({"/fps/issue/success", "/issuseSuccess.jsp"})
    public String issueSuccess(@RequestParam(name = "transactionId", required = false) Integer transactionId,
                               Model model) {
        model.addAttribute("transactionId", transactionId);
        return "issuseSuccess";
    }

    @GetMapping({"/fps/issue/already-collected", "/alreadyCollected.jsp"})
    public String alreadyCollected() {
        return "alreadyCollected";
    }

    @GetMapping({"/fps/issue/failed", "/issuseFailed.jsp"})
    public String issueFailed(@RequestParam(name = "message", required = false) String message,
                              Model model) {
        model.addAttribute("message", message == null
                ? "Ration could not be issued. Please check the beneficiary eligibility and stock."
                : message);
        return "issuseFailed";
    }

    // ------------------------------------------------------------- deliveries

    @GetMapping({"/fps/deliveries", "/ViewDeliveryRequestsServlet", "/deliveryRequests.jsp"})
    public String deliveryRequests(Model model) {
        List<DeliveryDTO> requests = deliveryService.allRequests();
        model.addAttribute("deliveryList", requests);
        return "deliveryRequests";
    }

    @GetMapping({"/fps/deliveries/assign", "/assignDelivery.jsp"})
    public String assignDeliveryForm(@RequestParam(name = "id") Integer id, Model model) {
        model.addAttribute("deliveryId", id);
        model.addAttribute("deliveryPersons", deliveryService.deliveryPersons());
        return "assignDelivery";
    }

    @PostMapping({"/fps/deliveries/assign", "/AssignDeliveryServlet"})
    public String assignDelivery(@RequestParam(name = "deliveryId") Integer deliveryId,
                                 @RequestParam(name = "deliveryPersonId") Integer deliveryPersonId,
                                 RedirectAttributes redirectAttributes) {
        try {
            deliveryService.assign(deliveryId, deliveryPersonId);
            redirectAttributes.addFlashAttribute("success", "Delivery agent assigned successfully.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
        }
        return "redirect:/fps/deliveries";
    }
}
