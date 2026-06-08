package com.clinic.controller;

import jakarta.validation.ConstraintViolationException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.stream.Collectors;

@ControllerAdvice(assignableTypes = AppointmentController.class)
public class AppointmentControllerAdvice {
    @ExceptionHandler(ConstraintViolationException.class)
    public String handleConstraintViolation(
            ConstraintViolationException ex,
            Model model,
            @RequestParam(value = "scope", defaultValue = "today", required = false) String currentScope,
            @RequestParam(value = "searchQuery", required = false) String searchQuery) {
        
    	
        String errorMsg = ex.getConstraintViolations().stream()
                .map(v -> v.getMessage())
                .collect(Collectors.joining(", "));
       
        model.addAttribute("bookingErrorMessage", errorMsg);
        model.addAttribute("showBookingModal", true);
       
        return "receptionist_pages/appointments-desk";
    }
}
