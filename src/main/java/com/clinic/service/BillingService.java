package com.clinic.service;

import com.clinic.model.Charge;
import com.clinic.model.Invoice;
import com.clinic.model.InsuranceClaim;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import com.clinic.model.PrescriptionItem;

public interface BillingService {
    Charge createCharge(Long encounterId, String code, String description, BigDecimal amount);
   
    Invoice generateInvoice(Long encounterId, Long patientId);
    
    Invoice recordPayment(Long invoiceId, BigDecimal paymentAmount);
    
    InsuranceClaim submitClaim(Long invoiceId, String insurerName);
    
    Map<String, Object> getBillingSummary(Long invoiceId);
    
    List<Invoice> getAllInvoices();
    
    List<Charge> getChargesByEncounterId(Long encounterId);

    List<Charge> createChargesForDispensedMedicines(Long encounterId, List<PrescriptionItem> dispensedItems);
}