package com.janseva.web;

import com.janseva.entity.AadhaarVerification;
import com.janseva.entity.Beneficiary;
import com.janseva.entity.EkycVerification;
import com.janseva.entity.Role;
import com.janseva.exception.BusinessException;
import com.janseva.exception.ForbiddenException;
import com.janseva.security.RequireRole;
import com.janseva.service.AadhaarService;
import com.janseva.service.BeneficiaryService;
import com.janseva.service.EkycService;
import com.janseva.service.FileStorageService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import javax.servlet.http.HttpSession;
import java.util.Locale;

/**
 * Serves identity documents that are stored outside the public web root.
 *
 * <p>Files are never addressed by path. The URL contains the database record id,
 * and the stored relative path is resolved from that record. Access is limited to
 * the owning beneficiary, an approved FPS dealer, or the administrator.</p>
 */
@Controller
@RequireRole({Role.ADMIN, Role.BENEFICIARY, Role.FPS})
public class FileController {

    private final AadhaarService aadhaarService;
    private final EkycService ekycService;
    private final BeneficiaryService beneficiaryService;
    private final FileStorageService fileStorageService;

    public FileController(AadhaarService aadhaarService,
                          EkycService ekycService,
                          BeneficiaryService beneficiaryService,
                          FileStorageService fileStorageService) {
        this.aadhaarService = aadhaarService;
        this.ekycService = ekycService;
        this.beneficiaryService = beneficiaryService;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping("/files/aadhaar/{id}")
    public ResponseEntity<Resource> aadhaar(@PathVariable("id") Integer id, HttpSession session) {
        AadhaarVerification record = aadhaarService.require(id);
        authorise(session, record.getBeneficiaryId());
        return serve(record.getAadhaarFile());
    }

    @GetMapping("/files/ekyc/{id}")
    public ResponseEntity<Resource> ekyc(@PathVariable("id") Integer id, HttpSession session) {
        EkycVerification record = ekycService.require(id);
        authorise(session, record.getBeneficiaryId());
        return serve(record.getPhotoFile());
    }

    private void authorise(HttpSession session, Integer beneficiaryId) {
        if (session == null) {
            throw new ForbiddenException("Please sign in to access this document.");
        }
        if (SessionSupport.isAdmin(session)) {
            return;
        }
        String role = SessionSupport.role(session);
        if (Role.FPS.name().equals(role)) {
            return;
        }
        if (Role.BENEFICIARY.name().equals(role)) {
            Beneficiary beneficiary = beneficiaryService.requireByUserId(SessionSupport.userId(session));
            if (beneficiary.getBeneficiaryId().equals(beneficiaryId)) {
                return;
            }
        }
        throw new ForbiddenException("You are not authorised to access this document.");
    }

    private ResponseEntity<Resource> serve(String relativePath) {
        if (relativePath == null || relativePath.trim().isEmpty()) {
            throw new BusinessException("The requested document is not available.");
        }
        Resource resource = fileStorageService.load(relativePath);
        String filename = resource.getFilename() == null ? "document" : resource.getFilename();
        return ResponseEntity.ok()
                .contentType(mediaType(filename))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + safeName(filename) + "\"")
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .header("X-Content-Type-Options", "nosniff")
                .body(resource);
    }

    private MediaType mediaType(String filename) {
        String lower = filename.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".pdf")) {
            return MediaType.APPLICATION_PDF;
        }
        if (lower.endsWith(".png")) {
            return MediaType.IMAGE_PNG;
        }
        return MediaType.IMAGE_JPEG;
    }

    private String safeName(String filename) {
        return filename.replaceAll("[^A-Za-z0-9._-]", "_");
    }
}
