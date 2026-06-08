package com.clinic.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.clinic.model.*;
import com.clinic.service.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Controller
public class NurseController {

    private final AppointmentService appointmentService;
    private final VitalsService vitalsService; 
    private final ClinicalNotesService notesService;
    private final BillingService billingService;
    private final EMRService encounterService;

    public NurseController(AppointmentService appointmentService, 
                           VitalsService vitalsService, 
                           ClinicalNotesService notesService,
                           BillingService billingService,
                           EMRService encounterService) {
        this.appointmentService = appointmentService;
        this.vitalsService = vitalsService;
        this.notesService = notesService;
        this.billingService = billingService;
        this.encounterService = encounterService;
    }

    @GetMapping("/nurse/desk")
    public String showNurseDesk(Model model, 
                                @RequestParam(value = "searchQuery", required = false) String searchQuery,
                                @RequestParam(value = "viewHistoryPatientId", required = false) Long viewHistoryPatientId) {
        try {
            List<Appointment> todayScheduledAppointments = appointmentService.getTodayScheduledAppointments(searchQuery);
            if (todayScheduledAppointments == null) {
                model.addAttribute("appointments", new ArrayList<Appointment>());
            } else {
                model.addAttribute("appointments", todayScheduledAppointments);
            }
            model.addAttribute("searchQuery", searchQuery != null ? searchQuery : "");
            
            if (viewHistoryPatientId != null) {
                List<Vitals> historyList = vitalsService.getVitalsHistoryByPatientId(viewHistoryPatientId);
                model.addAttribute("vitalsHistory", historyList != null ? historyList : new ArrayList<Vitals>());
                model.addAttribute("selectedPatientId", viewHistoryPatientId);
            } else {
                model.addAttribute("vitalsHistory", null);
                model.addAttribute("selectedPatientId", null);
            }
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("appointments", new ArrayList<Appointment>());
            model.addAttribute("vitalsHistory", null);
            model.addAttribute("searchQuery", "");
        }
        return "nurse_pages/nurse-desk"; 
    }

    @GetMapping("/nurse/vitals/form")
    public String showVitalsForm(@RequestParam("appointmentId") Long appointmentId,
                                 @RequestParam("patientId") Long patientId,
                                 @RequestParam("providerId") Long providerId,
                                 Model model) {
        try {
            Appointment appt = appointmentService.getAppointmentById(appointmentId);
            if (appt == null || appt.getAppointmentDateTime() == null || !appt.getAppointmentDateTime().toLocalDate().equals(LocalDate.now())) {
                return "redirect:/nurse/desk?error=unauthorized_triage_attempt";
            }
            model.addAttribute("appointmentId", appointmentId);
            model.addAttribute("patientId", patientId);
            model.addAttribute("providerId", providerId);
            return "nurse_pages/vitals-form"; 
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/nurse/desk?error=form_loading_failed";
        }
    }

    @PostMapping("/nurse/vitals/submit")
    public String submitPatientVitals(@RequestParam("appointmentId") Long appointmentId,
                                      @RequestParam("patientId") Long patientId,
                                      @RequestParam("providerId") Long providerId,
                                      @RequestParam("chiefComplaint") String chiefComplaint,
                                      @RequestParam("systolicBP") Integer systolicBP,
                                      @RequestParam("diastolicBP") Integer diastolicBP,
                                      @RequestParam("heartRate") Integer heartRate,
                                      @RequestParam("temperature") Double temperature,
                                      @RequestParam("spo2") Integer spo2,
                                      @RequestParam("weightKg") Double weightKg) {
        try {
            Appointment appt = appointmentService.getAppointmentById(appointmentId);
            if (appt == null || appt.getAppointmentDateTime() == null || !appt.getAppointmentDateTime().toLocalDate().equals(LocalDate.now())) {
                return "redirect:/nurse/desk?error=submission_rejected";
            }

            Vitals vitals = new Vitals();
            vitals.setAppointmentId(appointmentId);
            vitals.setPatientId(patientId);
            vitals.setProviderId(providerId);
            vitals.setChiefComplaint(chiefComplaint);
            vitals.setSystolicBP(systolicBP);
            vitals.setDiastolicBP(diastolicBP);
            vitals.setHeartRate(heartRate);
            vitals.setTemperature(temperature);
            vitals.setSpo2(spo2);
            vitals.setWeight(weightKg);
            vitals.setRecordedAt(LocalDateTime.now());
            
            vitalsService.recordVitals(vitals);
            appointmentService.updateAppointmentStatus(appointmentId, "CHECKED_IN");
            
            return "redirect:/nurse/desk?success=vitals_saved";
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/nurse/desk?error=database_persistence_failed";
        }
    }

    @GetMapping("/nurse/clinical-notes")
    public String displayClinicalNotesDesk(
            @RequestParam(value = "tab", defaultValue = "incomplete") String tab,
            @RequestParam(value = "appointmentId", required = false) Long appointmentId,
            Model model) {

        model.addAttribute("activeTab", tab);
        model.addAttribute("selectedAppointmentId", appointmentId);

        model.addAttribute("thAppointments", notesService.getAppointmentsByTab(tab));
        model.addAttribute("incompleteCount", notesService.getAppointmentsByTab("incomplete").size());
        model.addAttribute("completedCount", notesService.getAppointmentsByTab("completed").size());

        if (appointmentId != null) {
            Appointment appt = appointmentService.getAppointmentById(appointmentId);
            model.addAttribute("selectedAppointment", appt);
            
            if (appt != null) {
                try {
                    List<Vitals> history = vitalsService.getVitalsHistoryByPatientId(appt.getPatientId());
                    model.addAttribute("vitalsRecord", (history != null && !history.isEmpty()) ? history.get(0) : null);
                } catch (Exception e) {
                    model.addAttribute("vitalsRecord", null);
                }

                Vitals triageDetails = null;
                try {
                    List<Vitals> history = vitalsService.getVitalsHistoryByPatientId(appt.getPatientId());
                    if (history != null && !history.isEmpty()) {
                        triageDetails = history.get(0);
                    }
                } catch (Exception ignored) {}

                model.addAttribute("derivedChiefComplaint", triageDetails != null ? triageDetails.getChiefComplaint() : "No triage symptom recorded.");
                
               
                Encounter docEncounter = encounterService.getEncounterByAppointmentId(appointmentId);
                
                if (docEncounter != null) {
                    model.addAttribute("derivedDiagnosisNotes", docEncounter.getDiagnosis() != null ? docEncounter.getDiagnosis() : "Awaiting clinician input description...");
                    model.addAttribute("derivedTreatmentPlan", docEncounter.getTreatmentPlan() != null ? docEncounter.getTreatmentPlan() : "No active discharge plan logged.");
                } else {
                    model.addAttribute("derivedDiagnosisNotes", "Physician encounter not yet created for this appointment.");
                    model.addAttribute("derivedTreatmentPlan", "No treatment plan available yet.");
                }
                
                ClinicalNote nurseNote = notesService.getNoteByEncounter(appointmentId, appt.getPatientId());
                model.addAttribute("nurseNote", nurseNote);
            }
        }

        return "nurse_pages/nurse-clinical-notes";
    }

    @PostMapping("/nurse/clinical-notes/save")
    public String saveNurseClinicalNote(
            @RequestParam("appointmentId") Long appointmentId,
            @RequestParam("nurseClinicalNotes") String noteText,
            @RequestParam("tab") String currentTab) {
        
        Long temporaryNurseId = 1L; 
        
        try {
            Appointment appt = appointmentService.getAppointmentById(appointmentId);
            if (appt == null) {
                return "redirect:/nurse/clinical-notes?tab=" + currentTab + "&error=missing_encounter_master_record";
            }

            

            notesService.saveNurseNote(appointmentId, appt.getPatientId(), noteText, temporaryNurseId);

            Long realEncounterId = notesService.findRealEncounterId(appointmentId, appt.getPatientId());
            if (realEncounterId == null) {
                realEncounterId = appointmentId;
            }


        } catch (Exception mainException) {
            System.err.println("Core Exception caught in system stack:");
            mainException.printStackTrace();
            return "redirect:/nurse/clinical-notes?tab=" + currentTab + "&error=transaction_integrity_failed";
        }
        
        return "redirect:/nurse/clinical-notes?tab=" + currentTab + "&success=notes_saved_and_billed";
    }

}