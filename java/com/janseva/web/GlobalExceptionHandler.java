package com.janseva.web;

import com.janseva.exception.BusinessException;
import com.janseva.exception.FileStorageException;
import com.janseva.exception.ForbiddenException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import javax.servlet.http.HttpServletRequest;

/**
 * Renders a user-friendly error page for failures that are not handled by an
 * individual controller. Form controllers catch business errors locally so the
 * user keeps their input; this advice is the final safety net.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ForbiddenException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String forbidden(ForbiddenException ex, HttpServletRequest request, Model model) {
        return render(403, "Access denied", ex.getMessage(), request, model);
    }

    @ExceptionHandler({BusinessException.class, FileStorageException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String badRequest(RuntimeException ex, HttpServletRequest request, Model model) {
        return render(400, "Request could not be completed", ex.getMessage(), request, model);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String uploadTooLarge(MaxUploadSizeExceededException ex, HttpServletRequest request,
                                 Model model) {
        return render(400, "File too large",
                "The selected file is larger than the permitted upload limit.",
                request, model);
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String unexpected(Exception ex, HttpServletRequest request, Model model) {
        LOGGER.error("Unhandled request failure for {}", request.getRequestURI(), ex);
        return render(500, "Something went wrong",
                "The request could not be completed. Please try again or contact support.",
                request, model);
    }

    private String render(int status, String title, String message, HttpServletRequest request,
                          Model model) {
        model.addAttribute("status", status);
        model.addAttribute("error", title);
        model.addAttribute("message", message);
        model.addAttribute("path", request.getRequestURI());
        return "error";
    }
}
