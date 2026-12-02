package com.smartbite.common.exception;

import com.smartbite.admin.entity.SystemErrorLog;
import com.smartbite.admin.repository.SystemErrorLogRepository;
import com.smartbite.common.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.io.PrintWriter;
import java.io.StringWriter;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private final SystemErrorLogRepository errorLogRepository;

    public GlobalExceptionHandler(SystemErrorLogRepository errorLogRepository) {
        this.errorLogRepository = errorLogRepository;
    }

    private boolean isApiRequest(HttpServletRequest request) {
        String path = request.getRequestURI();
        String accept = request.getHeader("Accept");
        return (path != null && path.startsWith("/api/")) || (accept != null && accept.contains("application/json"));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public Object handleNotFound(ResourceNotFoundException ex, HttpServletRequest request, Model model) {
        log.warn("Resource not found: {} on path {}", ex.getMessage(), request.getRequestURI());
        if (isApiRequest(request)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error(ex.getMessage()));
        }
        model.addAttribute("status", 404);
        model.addAttribute("error", "Not Found");
        model.addAttribute("message", ex.getMessage());
        return "error/error";
    }

    @ExceptionHandler(BusinessRuleException.class)
    public Object handleBusinessRule(BusinessRuleException ex, HttpServletRequest request, Model model) {
        log.warn("Business rule violation: {} on path {}", ex.getMessage(), request.getRequestURI());
        if (isApiRequest(request)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.error(ex.getMessage()));
        }
        model.addAttribute("status", 400);
        model.addAttribute("error", "Bad Request");
        model.addAttribute("message", ex.getMessage());
        return "error/error";
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Object handleGeneralException(Exception ex, HttpServletRequest request, Model model) {
        log.error("Unhandled exception on path: " + request.getRequestURI(), ex);

        // Record to system error log table for administrative auditing
        try {
            StringWriter sw = new StringWriter();
            ex.printStackTrace(new PrintWriter(sw));
            String stackTrace = sw.toString();
            if (stackTrace.length() > 3000) stackTrace = stackTrace.substring(0, 3000);
            SystemErrorLog errorLog = new SystemErrorLog(request.getRequestURI(), ex.getMessage(), stackTrace);
            errorLogRepository.save(errorLog);
        } catch (Exception ignored) {}

        if (isApiRequest(request)) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An internal server error occurred. Please try again later."));
        }

        model.addAttribute("status", 500);
        model.addAttribute("error", "Server Error");
        model.addAttribute("message", "Something went wrong while processing your request. Please try again.");
        return "error/error";
    }
}
