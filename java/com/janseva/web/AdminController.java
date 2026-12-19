package com.janseva.web;

import com.janseva.dto.UserDTO;
import com.janseva.entity.Role;
import com.janseva.entity.User;
import com.janseva.entity.UserStatus;
import com.janseva.exception.BusinessException;
import com.janseva.security.RequireRole;
import com.janseva.service.AadhaarService;
import com.janseva.service.ComplaintService;
import com.janseva.service.DeliveryService;
import com.janseva.service.EkycService;
import com.janseva.service.RatingService;
import com.janseva.service.RationCardService;
import com.janseva.service.RationService;
import com.janseva.service.UserService;
import com.janseva.util.Dates;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequireRole(Role.ADMIN)
public class AdminController {

    private final UserService userService;
    private final AadhaarService aadhaarService;
    private final EkycService ekycService;
    private final RationCardService rationCardService;
    private final ComplaintService complaintService;
    private final RatingService ratingService;
    private final DeliveryService deliveryService;
    private final RationService rationService;

    public AdminController(UserService userService,
                           AadhaarService aadhaarService,
                           EkycService ekycService,
                           RationCardService rationCardService,
                           ComplaintService complaintService,
                           RatingService ratingService,
                           DeliveryService deliveryService,
                           RationService rationService) {
        this.userService = userService;
        this.aadhaarService = aadhaarService;
        this.ekycService = ekycService;
        this.rationCardService = rationCardService;
        this.complaintService = complaintService;
        this.ratingService = ratingService;
        this.deliveryService = deliveryService;
        this.rationService = rationService;
    }

    @GetMapping({"/admin/dashboard", "/admin_dashboard.jsp", "/adminDashboard.jsp"})
    public String dashboard(Model model) {
        model.addAttribute("pendingBeneficiaries", userService.count(Role.BENEFICIARY, UserStatus.PENDING));
        model.addAttribute("pendingFps", userService.count(Role.FPS, UserStatus.PENDING));
        model.addAttribute("pendingDelivery", userService.count(Role.DELIVERY, UserStatus.PENDING));
        model.addAttribute("pendingAadhaar", aadhaarService.pendingCount());
        model.addAttribute("pendingEkyc", ekycService.pendingCount());
        model.addAttribute("pendingRationCards", rationCardService.pendingCount());
        model.addAttribute("pendingComplaints", complaintService.pendingCount());
        model.addAttribute("deliveryRequests", deliveryService.pendingCount());
        return "admin_dashboard";
    }

    // ---------------------------------------------------------------- users

    @GetMapping({"/admin/users/beneficiaries", "/pendingBeneficiaries.jsp"})
    public String pendingBeneficiaries(Model model) {
        model.addAttribute("users", toDto(userService.pendingUsers(Role.BENEFICIARY)));
        model.addAttribute("roleLabel", "Beneficiaries");
        return "pendingBeneficiaries";
    }

    @GetMapping({"/admin/users/fps", "/pendingFPS.jsp"})
    public String pendingFps(Model model) {
        model.addAttribute("users", toDto(userService.pendingUsers(Role.FPS)));
        model.addAttribute("roleLabel", "FPS Dealers");
        return "pendingFPS";
    }

    @GetMapping({"/admin/users/delivery", "/pendingDelivery.jsp"})
    public String pendingDelivery(Model model) {
        model.addAttribute("users", toDto(userService.pendingUsers(Role.DELIVERY)));
        model.addAttribute("roleLabel", "Delivery Agents");
        return "pendingDelivery";
    }

    @RequestMapping(value = {"/admin/users/approve", "/AdminApproveUserServlet"},
            method = {RequestMethod.GET, RequestMethod.POST})
    public String approveUser(@RequestParam(name = "email") String email,
                              RedirectAttributes redirectAttributes) {
        try {
            User user = userService.approveUser(email);
            redirectAttributes.addFlashAttribute("success",
                    user.getFullName() + " has been approved.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    @RequestMapping(value = {"/admin/users/reject", "/AdminRejectUserServlet"},
            method = {RequestMethod.GET, RequestMethod.POST})
    public String rejectUser(@RequestParam(name = "email") String email,
                             RedirectAttributes redirectAttributes) {
        try {
            User user = userService.rejectUser(email);
            redirectAttributes.addFlashAttribute("success",
                    user.getFullName() + " has been rejected.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    // -------------------------------------------------------------- aadhaar

    @GetMapping({"/admin/aadhaar", "/pendingAadhaar.jsp"})
    public String pendingAadhaar(Model model) {
        model.addAttribute("pendingAadhaar", aadhaarService.pending());
        return "pendingAadhaar";
    }

    @RequestMapping(value = {"/admin/aadhaar/approve", "/ApproveAadhaarServlet"},
            method = {RequestMethod.GET, RequestMethod.POST})
    public String approveAadhaar(@RequestParam(name = "id") Integer id,
                                 RedirectAttributes redirectAttributes) {
        try {
            aadhaarService.approve(id);
            redirectAttributes.addFlashAttribute("success", "Aadhaar verification approved.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
        }
        return "redirect:/admin/aadhaar";
    }

    @RequestMapping(value = {"/admin/aadhaar/reject", "/RejectAadhaarServlet"},
            method = {RequestMethod.GET, RequestMethod.POST})
    public String rejectAadhaar(@RequestParam(name = "id") Integer id,
                                RedirectAttributes redirectAttributes) {
        try {
            aadhaarService.reject(id);
            redirectAttributes.addFlashAttribute("success", "Aadhaar verification rejected.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
        }
        return "redirect:/admin/aadhaar";
    }

    // ----------------------------------------------------------------- ekyc

    @GetMapping({"/admin/ekyc", "/pendingEKYC.jsp"})
    public String pendingEkyc(Model model) {
        model.addAttribute("pendingEkyc", ekycService.pending());
        return "pendingEKYC";
    }

    @RequestMapping(value = {"/admin/ekyc/approve", "/ApproveEKYCServlet"},
            method = {RequestMethod.GET, RequestMethod.POST})
    public String approveEkyc(@RequestParam(name = "id") Integer id,
                              RedirectAttributes redirectAttributes) {
        try {
            ekycService.approve(id);
            redirectAttributes.addFlashAttribute("success", "e-KYC verification approved.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
        }
        return "redirect:/admin/ekyc";
    }

    @RequestMapping(value = {"/admin/ekyc/reject", "/RejectEKYCServlet"},
            method = {RequestMethod.GET, RequestMethod.POST})
    public String rejectEkyc(@RequestParam(name = "id") Integer id,
                             RedirectAttributes redirectAttributes) {
        try {
            ekycService.reject(id);
            redirectAttributes.addFlashAttribute("success", "e-KYC verification rejected.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
        }
        return "redirect:/admin/ekyc";
    }

    // ----------------------------------------------------------- ration cards

    @GetMapping({"/admin/ration-cards", "/pendingRationCards.jsp"})
    public String pendingRationCards(Model model) {
        model.addAttribute("applications", rationCardService.pending());
        return "pendingRationCards";
    }

    @RequestMapping(value = {"/admin/ration-cards/approve", "/ApproveRationCardServlet"},
            method = {RequestMethod.GET, RequestMethod.POST})
    public String approveRationCard(@RequestParam(name = "id") Integer id,
                                    RedirectAttributes redirectAttributes) {
        try {
            String cardNo = rationCardService.approve(id);
            redirectAttributes.addFlashAttribute("success",
                    "Ration card approved. Card number: " + cardNo);
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
        }
        return "redirect:/admin/ration-cards";
    }

    @RequestMapping(value = {"/admin/ration-cards/reject", "/RejectRationCardServlet"},
            method = {RequestMethod.GET, RequestMethod.POST})
    public String rejectRationCard(@RequestParam(name = "id") Integer id,
                                   @RequestParam(name = "remarks", required = false) String remarks,
                                   RedirectAttributes redirectAttributes) {
        try {
            rationCardService.reject(id, remarks);
            redirectAttributes.addFlashAttribute("success", "Ration card application rejected.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
        }
        return "redirect:/admin/ration-cards";
    }

    // ------------------------------------------------------------ complaints

    @GetMapping({"/admin/complaints", "/AdminComplaintsServlet", "/adminComplaints.jsp"})
    public String complaints(Model model) {
        model.addAttribute("complaints", complaintService.all());
        return "adminComplaints";
    }

    @RequestMapping(value = {"/admin/complaints/resolve", "/ResolveComplaintServlet"},
            method = {RequestMethod.GET, RequestMethod.POST})
    public String resolveComplaint(@RequestParam(name = "complaintId") Integer complaintId,
                                   @RequestParam(name = "remarks") String remarks,
                                   RedirectAttributes redirectAttributes) {
        try {
            complaintService.resolve(complaintId, remarks);
            redirectAttributes.addFlashAttribute("success", "Complaint resolved.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
        }
        return "redirect:/admin/complaints";
    }

    // --------------------------------------------------------------- ratings

    @GetMapping({"/admin/ratings", "/ViewRatingsServlet", "/ratingsReport.jsp"})
    public String ratings(Model model) {
        model.addAttribute("ratings", ratingService.all());
        return "ratingsReport";
    }

    // ---------------------------------------------------------- transactions

    @GetMapping({"/admin/transactions", "/AdminTransactionsServlet", "/adminTransactions.jsp"})
    public String transactions(Model model) {
        model.addAttribute("transactions", rationService.allTransactions());
        return "adminTransactions";
    }

    private List<UserDTO> toDto(List<User> users) {
        List<UserDTO> result = new ArrayList<UserDTO>();
        for (User user : users) {
            UserDTO dto = new UserDTO();
            dto.setUserId(user.getUserId());
            dto.setFullName(user.getFullName());
            dto.setEmail(user.getEmail());
            dto.setMobile(user.getMobile());
            dto.setRole(user.getRole() == null ? null : user.getRole().name());
            dto.setStatus(user.getStatus() == null ? null : user.getStatus().name());
            dto.setCreatedAt(Dates.dateTime(user.getCreatedAt()));
            result.add(dto);
        }
        return result;
    }
}
