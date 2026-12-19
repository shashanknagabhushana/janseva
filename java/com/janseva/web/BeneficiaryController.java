package com.janseva.web;

import com.janseva.dto.BeneficiaryDTO;
import com.janseva.dto.FamilyMemberDTO;
import com.janseva.dto.UserDTO;
import com.janseva.entity.Beneficiary;
import com.janseva.entity.Role;
import com.janseva.entity.User;
import com.janseva.exception.BusinessException;
import com.janseva.exception.FileStorageException;
import com.janseva.security.RequireRole;
import com.janseva.service.AadhaarService;
import com.janseva.service.BeneficiaryService;
import com.janseva.service.ComplaintService;
import com.janseva.service.EkycService;
import com.janseva.service.RationCardService;
import com.janseva.service.RationService;
import com.janseva.service.RatingService;
import com.janseva.service.SlotService;
import com.janseva.service.UserService;
import com.janseva.service.NotificationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequireRole(Role.BENEFICIARY)
public class BeneficiaryController {

    private final BeneficiaryService beneficiaryService;
    private final AadhaarService aadhaarService;
    private final EkycService ekycService;
    private final RationCardService rationCardService;
    private final SlotService slotService;
    private final ComplaintService complaintService;
    private final RatingService ratingService;
    private final RationService rationService;
    private final UserService userService;
    private final NotificationService notificationService;

    public BeneficiaryController(BeneficiaryService beneficiaryService,
                                 AadhaarService aadhaarService,
                                 EkycService ekycService,
                                 RationCardService rationCardService,
                                 SlotService slotService,
                                 ComplaintService complaintService,
                                 RatingService ratingService,
                                 RationService rationService,
                                 UserService userService,
                                 NotificationService notificationService) {
        this.beneficiaryService = beneficiaryService;
        this.aadhaarService = aadhaarService;
        this.ekycService = ekycService;
        this.rationCardService = rationCardService;
        this.slotService = slotService;
        this.complaintService = complaintService;
        this.ratingService = ratingService;
        this.rationService = rationService;
        this.userService = userService;
        this.notificationService = notificationService;
    }

    @GetMapping({"/beneficiary/dashboard", "/beneficiary_dashboard.jsp"})
    public String dashboard(HttpSession session, Model model) {
        Integer beneficiaryId = SessionSupport.beneficiaryId(session);
        model.addAttribute("username", SessionSupport.displayName(session));
        model.addAttribute("notifications", notificationService.latest(beneficiaryId));
        model.addAttribute("unreadNotifications", notificationService.unreadCount(beneficiaryId));
        model.addAttribute("familyCount", beneficiaryService.familyCount(beneficiaryId));
        model.addAttribute("rationCardEligible", rationCardService.canApply(beneficiaryId));
        model.addAttribute("rationCardBlockers", rationCardService.applicationBlockers(beneficiaryId));
        return "beneficiary_dashboard";
    }

    @GetMapping("/beneficiary/notifications")
    public String notifications(HttpSession session, Model model) {
        Integer beneficiaryId = SessionSupport.beneficiaryId(session);
        model.addAttribute("notifications", notificationService.all(beneficiaryId));
        notificationService.markAllRead(beneficiaryId);
        return "beneficiaryNotifications";
    }

    // ---------------------------------------------------------------- family

    @GetMapping({"/beneficiary/family", "/addFamilyMember.jsp"})
    public String addFamilyForm(Model model) {
        model.addAttribute("today", LocalDate.now().toString());
        return "addFamilyMember";
    }

    @PostMapping({"/beneficiary/family", "/AddFamilyMemberServlet"})
    public String addFamilyMember(@RequestParam(name = "memberName") String memberName,
                                  @RequestParam(name = "age") Integer age,
                                  @RequestParam(name = "relation") String relation,
                                  @RequestParam(name = "aadhaarNo", required = false) String aadhaarNo,
                                  HttpSession session,
                                  Model model) {
        try {
            FamilyMemberDTO dto = new FamilyMemberDTO();
            dto.setMemberName(memberName);
            dto.setAge(age);
            dto.setRelation(relation);
            dto.setAadhaarNo(aadhaarNo);
            beneficiaryService.addFamilyMember(SessionSupport.beneficiaryId(session), dto);
            model.addAttribute("success", "Family member added successfully.");
        } catch (BusinessException ex) {
            model.addAttribute("message", ex.getMessage());
        }
        return "addFamilyMember";
    }

    @GetMapping({"/beneficiary/family/list", "/ViewFamilyMembersServlet", "/familyMembers.jsp"})
    public String familyMembers(HttpSession session, Model model) {
        List<FamilyMemberDTO> members = beneficiaryService
                .familyMembers(SessionSupport.beneficiaryId(session));
        model.addAttribute("members", members);
        model.addAttribute("familyCount", beneficiaryService
                .familyCount(SessionSupport.beneficiaryId(session)));
        return "familyMembers";
    }

    @GetMapping({"/beneficiary/family/delete", "/DeleteFamilyMemberServlet"})
    public String deleteFamilyMember(@RequestParam(name = "id") Integer id,
                                     HttpSession session,
                                     RedirectAttributes redirectAttributes) {
        try {
            beneficiaryService.deleteFamilyMember(SessionSupport.beneficiaryId(session), id);
            redirectAttributes.addFlashAttribute("success", "Family member removed.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
        }
        return "redirect:/beneficiary/family/list";
    }

    // --------------------------------------------------------------- aadhaar

    @GetMapping({"/beneficiary/aadhaar", "/uploadAadhaar.jsp"})
    public String uploadAadhaarForm() {
        return "uploadAadhaar";
    }

    @PostMapping({"/beneficiary/aadhaar", "/UploadAadhaarServlet"})
    public String uploadAadhaar(@RequestParam(name = "aadhaarNo") String aadhaarNo,
                                @RequestParam(name = "aadhaarFile") MultipartFile aadhaarFile,
                                HttpSession session,
                                Model model) {
        try {
            aadhaarService.upload(SessionSupport.beneficiaryId(session), aadhaarNo, aadhaarFile);
            model.addAttribute("success", "Aadhaar document uploaded. Verification is pending.");
        } catch (BusinessException | FileStorageException ex) {
            model.addAttribute("message", ex.getMessage());
        }
        return "uploadAadhaar";
    }

    @GetMapping({"/beneficiary/aadhaar/status", "/ViewAadhaarStatusServlet", "/aadhaarStatus.jsp"})
    public String aadhaarStatus(HttpSession session, Model model) {
        model.addAttribute("aadhaar", aadhaarService.status(SessionSupport.beneficiaryId(session)));
        return "aadhaarStatus";
    }

    // ------------------------------------------------------------------ ekyc

    @GetMapping({"/beneficiary/ekyc", "/uploadPhoto.jsp"})
    public String uploadPhotoForm() {
        return "uploadPhoto";
    }

    @PostMapping({"/beneficiary/ekyc", "/UploadPhotoServlet"})
    public String uploadPhoto(@RequestParam(name = "photo") MultipartFile photo,
                              HttpSession session,
                              Model model) {
        try {
            ekycService.upload(SessionSupport.beneficiaryId(session), photo);
            model.addAttribute("success", "Photograph uploaded. e-KYC verification is pending.");
        } catch (BusinessException | FileStorageException ex) {
            model.addAttribute("message", ex.getMessage());
        }
        return "uploadPhoto";
    }

    @GetMapping({"/beneficiary/ekyc/status", "/ViewEKYCStatusServlet", "/ekycStatus.jsp"})
    public String ekycStatus(HttpSession session, Model model) {
        model.addAttribute("ekyc", ekycService.status(SessionSupport.beneficiaryId(session)));
        return "ekycStatus";
    }

    // ------------------------------------------------------------ ration card

    @GetMapping({"/beneficiary/ration-card", "/applyRationCard.jsp"})
    public String applyRationCardForm(HttpSession session, Model model) {
        Integer beneficiaryId = SessionSupport.beneficiaryId(session);
        model.addAttribute("familyCount", beneficiaryService.familyCount(beneficiaryId));
        populateRationEligibility(beneficiaryId, model);
        return "applyRationCard";
    }

    @PostMapping({"/beneficiary/ration-card", "/ApplyRationCardServlet"})
    public String applyRationCard(@RequestParam(name = "cardType") String cardType,
                                  @RequestParam(name = "annualIncome") String annualIncome,
                                  HttpSession session,
                                  Model model) {
        Integer beneficiaryId = SessionSupport.beneficiaryId(session);
        try {
            BigDecimal income = new BigDecimal(annualIncome.trim());
            rationCardService.apply(beneficiaryId, cardType, income);
            model.addAttribute("success", "Ration card application submitted successfully.");
        } catch (NumberFormatException ex) {
            model.addAttribute("error", "Please enter a valid annual income.");
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
        }
        model.addAttribute("familyCount", beneficiaryService.familyCount(beneficiaryId));
        populateRationEligibility(beneficiaryId, model);
        return "applyRationCard";
    }

    private void populateRationEligibility(Integer beneficiaryId, Model model) {
        List<String> blockers = rationCardService.applicationBlockers(beneficiaryId);
        model.addAttribute("applicationBlockers", blockers);
        model.addAttribute("rationCardEligible", blockers.isEmpty());
        model.addAttribute("familyMembers", beneficiaryService.familyMembers(beneficiaryId));
        model.addAttribute("aadhaarStatus", aadhaarService.status(beneficiaryId));
        model.addAttribute("ekycStatus", ekycService.status(beneficiaryId));
    }

    @GetMapping({"/beneficiary/ration-card/status", "/ViewRationStatusServlet", "/rationStatus.jsp"})
    public String rationStatus(HttpSession session, Model model) {
        model.addAttribute("ration", rationCardService.status(SessionSupport.beneficiaryId(session)));
        return "rationStatus";
    }

    // ----------------------------------------------------------------- slots

    @GetMapping({"/beneficiary/slots", "/bookSlot.jsp"})
    public String bookSlotForm(Model model) {
        model.addAttribute("fpsOptions", slotService.fpsOptions());
        model.addAttribute("slots", slotService.allowedSlots());
        return "bookSlot";
    }

    @PostMapping({"/beneficiary/slots", "/BookSlotServlet"})
    public String bookSlot(@RequestParam(name = "fpsUserId") Integer fpsUserId,
                           @RequestParam(name = "bookingDate") String bookingDate,
                           @RequestParam(name = "timeSlot") String timeSlot,
                           HttpSession session,
                           Model model) {
        Integer beneficiaryId = SessionSupport.beneficiaryId(session);
        try {
            slotService.book(beneficiaryId, fpsUserId, LocalDate.parse(bookingDate.trim()), timeSlot);
            model.addAttribute("success", "Slot booked successfully.");
        } catch (BusinessException ex) {
            model.addAttribute("message", ex.getMessage());
        } catch (RuntimeException ex) {
            model.addAttribute("message", "Please enter a valid booking date.");
        }
        model.addAttribute("fpsOptions", slotService.fpsOptions());
        model.addAttribute("slots", slotService.allowedSlots());
        return "bookSlot";
    }

    @GetMapping({"/beneficiary/slots/status", "/ViewSlotStatusServlet", "/slotStatus.jsp"})
    public String slotStatus(HttpSession session, Model model) {
        model.addAttribute("slot", slotService.latest(SessionSupport.beneficiaryId(session)));
        return "slotStatus";
    }

    // ------------------------------------------------------------ complaints

    @GetMapping({"/beneficiary/complaints/new", "/submitComplaint.jsp"})
    public String submitComplaintForm() {
        return "submitComplaint";
    }

    @PostMapping({"/beneficiary/complaints", "/SubmitComplaintServlet"})
    public String submitComplaint(@RequestParam(name = "subject") String subject,
                                  @RequestParam(name = "description") String description,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        try {
            complaintService.submit(SessionSupport.beneficiaryId(session), subject, description);
            redirectAttributes.addFlashAttribute("success", "Complaint submitted successfully.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
        }
        return "redirect:/beneficiary/complaints";
    }

    @GetMapping({"/beneficiary/complaints", "/ViewComplaintsServlet", "/myComplaints.jsp"})
    public String myComplaints(HttpSession session, Model model) {
        model.addAttribute("complaints", complaintService
                .forBeneficiary(SessionSupport.beneficiaryId(session)));
        return "myComplaints";
    }

    // --------------------------------------------------------------- ratings

    @GetMapping({"/beneficiary/ratings", "/submitRatings.jsp"})
    public String submitRatingForm(@RequestParam(name = "msg", required = false) String msg,
                                   Model model) {
        model.addAttribute("fpsOptions", options(Role.FPS));
        model.addAttribute("deliveryOptions", options(Role.DELIVERY));
        model.addAttribute("msg", msg);
        return "submitRatings";
    }

    @PostMapping({"/beneficiary/ratings", "/SubmitRatingServlet"})
    public String submitRating(@RequestParam(name = "targetType") String targetType,
                               @RequestParam(name = "targetId") Integer targetId,
                               @RequestParam(name = "rating") Integer rating,
                               @RequestParam(name = "feedback", required = false) String feedback,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        try {
            ratingService.submit(SessionSupport.beneficiaryId(session), targetType, targetId,
                    rating, feedback);
            redirectAttributes.addAttribute("msg", "success");
        } catch (BusinessException ex) {
            redirectAttributes.addAttribute("msg", "failed");
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
        }
        return "redirect:/beneficiary/ratings";
    }

    // ---------------------------------------------------------------- profile

    @GetMapping("/beneficiary/profile")
    public String profile(HttpSession session, Model model) {
        model.addAttribute("profile", beneficiaryService.profile(SessionSupport.userId(session)));
        return "beneficiaryProfile";
    }

    @PostMapping({"/beneficiary/profile", "/UpdateProfileServlet"})
    public String updateProfile(@RequestParam(name = "gender", required = false) String gender,
                                @RequestParam(name = "dob", required = false) String dob,
                                @RequestParam(name = "address", required = false) String address,
                                @RequestParam(name = "district", required = false) String district,
                                @RequestParam(name = "pincode", required = false) String pincode,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        try {
            BeneficiaryDTO dto = new BeneficiaryDTO();
            dto.setGender(gender);
            dto.setDob(dob);
            dto.setAddress(address);
            dto.setDistrict(district);
            dto.setPincode(pincode);
            beneficiaryService.updateProfile(SessionSupport.userId(session), dto);
            redirectAttributes.addFlashAttribute("success", "Profile updated successfully.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
        }
        return "redirect:/beneficiary/profile";
    }

    // ----------------------------------------------------------- transactions

    @GetMapping({"/beneficiary/transactions", "/ViewTransactionsServlet", "/beneficiaryTransactions.jsp"})
    public String transactions(HttpSession session, Model model) {
        Beneficiary beneficiary = beneficiaryService.requireByUserId(SessionSupport.userId(session));
        model.addAttribute("transactions",
                rationService.historyForBeneficiary(beneficiary.getBeneficiaryId()));
        return "beneficiaryTransactions";
    }

    private List<UserDTO> options(Role role) {
        List<UserDTO> result = new java.util.ArrayList<UserDTO>();
        for (User user : userService.approvedUsers(role)) {
            UserDTO dto = new UserDTO();
            dto.setUserId(user.getUserId());
            dto.setFullName(user.getFullName());
            result.add(dto);
        }
        return result;
    }
}
