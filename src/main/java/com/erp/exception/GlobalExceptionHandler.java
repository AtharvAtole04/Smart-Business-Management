package com.erp.exception;

import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.ui.Model;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.erp.util.SqlConstraintUtil;

@ControllerAdvice(basePackages = "com.erp.controller")
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public String handleTypeMismatch(MethodArgumentTypeMismatchException ex,
                                     HttpServletRequest request,
                                     Model model) {
        model.addAttribute("errorTitle", "Invalid Request Parameter");
        model.addAttribute("errorMessage",
                "Invalid value for parameter '" + ex.getName() + "'. Please check your input and try again.");
        model.addAttribute("backUrl", resolveBackUrl(request));
        return "error/error";
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public String handleMissingParam(MissingServletRequestParameterException ex,
                                     HttpServletRequest request,
                                     Model model) {
        model.addAttribute("errorTitle", "Missing Required Parameter");
        model.addAttribute("errorMessage",
                "Required parameter '" + ex.getParameterName() + "' is missing.");
        model.addAttribute("backUrl", resolveBackUrl(request));
        return "error/error";
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleNotFound(ResourceNotFoundException ex,
                                 HttpServletRequest request,
                                 Model model) {
        model.addAttribute("errorTitle", "Record Not Found");
        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("backUrl", resolveBackUrl(request));
        return "error/error";
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public String handleDataIntegrity(DataIntegrityViolationException ex,
                                      HttpServletRequest request,
                                      Model model) {
        log.warn("Data integrity violation on {}", request.getRequestURI(), ex);
        model.addAttribute("errorTitle", "Database Constraint Error");
        model.addAttribute("errorMessage",
                SqlConstraintUtil.resolveFriendlyMessage(ex,
                        "Operation could not be completed due to a database constraint."));
        model.addAttribute("backUrl", resolveBackUrl(request));
        return "error/error";
    }

    @ExceptionHandler(Exception.class)
    public String handleGenericException(Exception ex,
                                         HttpServletRequest request,
                                         Model model) {
        log.error("Unhandled error on {}", request.getRequestURI(), ex);
        model.addAttribute("errorTitle", "Unexpected Error");
        model.addAttribute("errorMessage",
                "An unexpected error occurred while processing your request.");
        model.addAttribute("backUrl", resolveBackUrl(request));
        return "error/error";
    }

    private String resolveBackUrl(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String ctx = request.getContextPath();
        if (uri != null && uri.contains("/categories")) {
            return ctx + "/categories";
        }
        return ctx + "/products";
    }
}
