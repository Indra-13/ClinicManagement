package com.clinic.controller;

import com.clinic.model.Invoice;
import com.clinic.model.Charge;
import com.clinic.model.Encounter;
import com.clinic.repository.ChargeRepository;
import com.clinic.repository.EncounterRepository;
import com.clinic.service.BillingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class BillingController {

    @Autowired 
    private BillingService billingService;

    @Autowired
    private ChargeRepository chargeRepository;

    @Autowired
    private EncounterRepository encounterRepository;

    
    @PreAuthorize("hasRole('ROLE_BILLING_CLERK')")
    @GetMapping("/billing")
    public String showBillingDashboard(Model model) {
        List<Invoice> activeInvoices = billingService.getAllInvoices(); 
        model.addAttribute("invoices", activeInvoices);
        return "billingClerk_pages/billing"; 
    }

   
    @GetMapping("/ui/billing")
    public String renderBillingDesk(Model model) {
        List<Invoice> activeInvoices = billingService.getAllInvoices();
        model.addAttribute("invoices", activeInvoices); 
        return "billingClerk_pages/billing"; 
    }

    @PostMapping("/ui/billing/charge") 
    public String addItemizedCharge(@RequestParam Long encounterId, 
                                    @RequestParam String code,
                                    @RequestParam String description, 
                                    @RequestParam BigDecimal amount) {
        
        billingService.createCharge(encounterId, code, description, amount);
        return "redirect:/ui/billing"; 
    }

    @PostMapping("/ui/billing/invoice/generate")
    public String generateInvoice(@RequestParam Long encounterId, @RequestParam Long patientId) {
        try {
            Invoice invoice = billingService.generateInvoice(encounterId, patientId);
           
            return "redirect:/ui/billing";
        } catch (IllegalStateException e) {
            if ("NO_CHARGES_FOUND".equals(e.getMessage())) {
                return "redirect:/ui/patient/dashboard";
            }
            
            e.printStackTrace();
            return "redirect:/ui/billing?error=invoice_failed";
        } catch (Exception ex) {
            ex.printStackTrace();
            return "redirect:/ui/billing?error=invoice_failed";
        }
    }

    @PostMapping("/ui/billing/payment") 
    public String postPaymentAmount(@RequestParam Long invoiceId, @RequestParam BigDecimal amount) {
        billingService.recordPayment(invoiceId, amount);
        return "redirect:/ui/billing";
    }

    @PostMapping("/ui/billing/claim/submit") 
    public String sendInsuranceClaim(@RequestParam Long invoiceId, @RequestParam String insurerName,
                                     org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        try {
            billingService.submitClaim(invoiceId, insurerName);
            redirectAttributes.addFlashAttribute("successMessage", "Insurance claim submitted successfully. Invoice marked as PAID.");
        } catch (RuntimeException e) {
            if (e.getMessage() != null && e.getMessage().startsWith("INSUFFICIENT_COVERAGE:")) {
                String errorMsg = e.getMessage().substring("INSUFFICIENT_COVERAGE:".length());
                redirectAttributes.addFlashAttribute("errorMessage", errorMsg);
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "Claim submission failed: " + e.getMessage());
            }
        }
        return "redirect:/ui/billing";
    }

    @GetMapping("/ui/billing/charges/encounter/{encounterId}")
    @ResponseBody
    public ResponseEntity<List<Charge>> getUnbilledChargesByEncounter(@PathVariable Long encounterId) {
        List<Charge> charges = chargeRepository.findByEncounterId(encounterId);
        return ResponseEntity.ok(charges);
    }

   
    @GetMapping("/api/billing/setup-preview/{encounterId}")
    @ResponseBody
    public ResponseEntity<?> getBillingPreview(@PathVariable Long encounterId) {
      
        List<Charge> charges = billingService.getChargesByEncounterId(encounterId);
        Long patientId = null;
        String patientName = null;
        String insuranceProvider = null;
        String policyNumber = null;
        boolean hasInsurance = false;

        
        Encounter encounter = encounterRepository.findById(encounterId).orElse(null);
        if (encounter != null) {
            patientId = encounter.getPatientId();
        }

        if (!charges.isEmpty()) {
            try {
                Invoice invoice = billingService.generateInvoice(encounterId, patientId);
                if (invoice != null) {
                    if (patientId == null) patientId = invoice.getPatientId();
                    patientName = invoice.getPatientName();
                    insuranceProvider = invoice.getInsuranceProvider();
                    policyNumber = invoice.getPolicyNumber();
                    hasInsurance = invoice.isHasInsurance();
                }
            } catch (Exception ignored) {}
        }
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("charges", charges);
        result.put("patientId", patientId);
        result.put("patientName", patientName);
        result.put("insuranceProvider", insuranceProvider);
        result.put("policyNumber", policyNumber);
        result.put("hasInsurance", hasInsurance);
        return ResponseEntity.ok(result);
    }

 
    @PostMapping("/api/billing/generate-invoice")
    @ResponseBody
    public ResponseEntity<?> generateAndStoreInvoice(@RequestParam Long encounterId, @RequestParam Long patientId) {
        try {
            Invoice invoice = billingService.generateInvoice(encounterId, patientId);
            return ResponseEntity.ok(invoice);
        } catch (IllegalStateException e) {
            if ("NO_CHARGES_FOUND".equals(e.getMessage())) {
                return ResponseEntity.badRequest().body("No charges found for this encounter.");
            }
            throw e;
        }
    }
}