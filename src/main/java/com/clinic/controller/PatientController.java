//package com.clinic.controller;
//
//import java.util.List;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.validation.BindingResult;
//import org.springframework.web.bind.annotation.*;
//
//import com.clinic.model.Patient;
//import com.clinic.service.PatientService;
//import jakarta.validation.Valid;
//import com.clinic.repository.PatientRepository;
//import com.clinic.repository.InsuranceRepository;
//import com.clinic.model.Insurance;
//
//@Controller
//@RequestMapping("/patientsui")
//public class PatientController {
//	
//    private final PatientRepository patientRepository;
//    private final PatientService patientService;
//    private final InsuranceRepository insuranceRepository;
//
//    @Autowired
//    public PatientController(PatientService patientService, PatientRepository patientRepository, InsuranceRepository insuranceRepository) {
//        this.patientService = patientService;
//        this.patientRepository = patientRepository;
//        this.insuranceRepository = insuranceRepository;
//    }
//     
//   
//    @GetMapping("/list")
//    public String listPatients(@RequestParam(value = "searchTerm", required = false) String searchTerm, Model model) {
//        List<Patient> patients;
//        
//        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
//            patients = patientService.searchPatients(searchTerm);
//            model.addAttribute("searchTerm", searchTerm.trim());
//        } else {
//            patients = patientService.getAllPatients();
//        }
//        
//        model.addAttribute("patients", patients);
//        
//        if (!model.containsAttribute("patient")) {
//            model.addAttribute("patient", new Patient());
//        }
//       
//        List<Insurance> insuranceList = insuranceRepository.findAll();
//        model.addAttribute("insuranceList", insuranceList);
//        return "receptionist_pages/dashboard";
//    }
//
//   
//    @GetMapping("/search")
//    public String searchPatients(@RequestParam(value = "searchTerm", required = false) String searchTerm, Model model) {
//        return listPatients(searchTerm, model);
//    }
//    
// 
//   
//    
//    @GetMapping("/next-mrn")
//    @ResponseBody
//    public String getNextMrn() {
//        return patientService.getNextMedicalRecordNumber();
//    }
//
//    @PostMapping("/register")
//    public String processRegistrationForm(@Valid @ModelAttribute("patient") Patient incomingFormValues, BindingResult result, Model model) {
//      
//        incomingFormValues.setGender(normalizeGenderToFullWord(incomingFormValues.getGender()));
//        if (incomingFormValues.getStatus() == null || incomingFormValues.getStatus().isEmpty()) {
//            incomingFormValues.setStatus("ACTIVE");
//        }
//       
//        if ("Yes".equalsIgnoreCase(incomingFormValues.getInsured()) && incomingFormValues.getPrimaryInsuranceId() != null) {
//            Insurance insurance = insuranceRepository.findById(incomingFormValues.getPrimaryInsuranceId()).orElse(null);
//            if (insurance != null) {
//                incomingFormValues.setInsuranceAmount(insurance.getCoverageAmount());
//                incomingFormValues.setInsuranceName(insurance.getInsurerName());
//            }
//        } else {
//            incomingFormValues.setPrimaryInsuranceId(null);
//            incomingFormValues.setInsuranceAmount(java.math.BigDecimal.ZERO);
//            incomingFormValues.setInsuranceName(null);
//        }
//        
//        if (result.hasErrors()) {
//            List<Insurance> insuranceList = insuranceRepository.findAll();
//            model.addAttribute("insuranceList", insuranceList);
//            model.addAttribute("patients", patientService.getAllPatients());
//            model.addAttribute("showModal", true); 
//            return "receptionist_pages/dashboard";
//        }
//        
//        patientRepository.save(incomingFormValues);
//        return "redirect:/patientsui/list?success=provisioned";
//    }
//   
//     
//    @GetMapping("/insurance/coverage/{id}")
//    @ResponseBody
//    public ResponseEntity<?> getInsuranceCoverage(@PathVariable("id") Long id) {
//        Insurance insurance = insuranceRepository.findById(id).orElse(null);
//        if (insurance == null) {
//            return ResponseEntity.notFound().build();
//        }
//        return ResponseEntity.ok().body(java.util.Map.of("coverageAmount", insurance.getCoverageAmount()));
//    }
//
//    @PostMapping("/save")
//    public String savePatient(@Valid @ModelAttribute("patient") Patient patient, BindingResult result) {
//        if (result.hasErrors()) {
//            return "receptionist_pages/register-patient";
//        }
//        
//        patient.setGender(normalizeGenderToFullWord(patient.getGender()));
//        patientService.registerPatient(patient);
//        return "redirect:/patientsui/list"; 
//    }
//
//    @GetMapping("/view/{id}")
//    public String getPatientDetails(@PathVariable("id") Long id, Model model) {
//        Patient patient = patientService.getPatientDetails(id);
//        model.addAttribute("patient", patient);
//        return "receptionist_pages/patient-details"; 
//    }
//
//    @GetMapping("/edit/{id}")
//    public String showEditForm(@PathVariable("id") Long id, Model model) {
//        Patient patient = patientService.getPatientDetails(id);
//        model.addAttribute("patient", patient);
//        List<Insurance> insuranceList = insuranceRepository.findAll();
//        model.addAttribute("insuranceList", insuranceList);
//        return "receptionist_pages/edit-patient";
//    }
//
//    @PostMapping("/update/{id}")
//    public String updatePatient(@PathVariable("id") Long id, 
//                                @Valid @ModelAttribute("patient") Patient patient, 
//                                BindingResult result, Model model) {
//        if (result.hasErrors()) {
//            patient.setPatientId(id);
//            List<Insurance> insuranceList = insuranceRepository.findAll();
//            model.addAttribute("insuranceList", insuranceList);
//            return "receptionist_pages/edit-patient";
//        }
//       
//        patient.setGender(normalizeGenderToFullWord(patient.getGender()));
//       
//        if ("Yes".equalsIgnoreCase(patient.getInsured()) && patient.getPrimaryInsuranceId() != null) {
//            Insurance insurance = insuranceRepository.findById(patient.getPrimaryInsuranceId()).orElse(null);
//            if (insurance != null) {
//                patient.setInsuranceAmount(insurance.getCoverageAmount());
//                patient.setInsuranceName(insurance.getInsurerName());
//            }
//        } else {
//            patient.setPrimaryInsuranceId(null);
//            patient.setInsuranceAmount(java.math.BigDecimal.ZERO);
//            patient.setInsuranceName(null);
//        }
//        patientService.updatePatient(id, patient);
//        return "redirect:/patientsui/list";
//    }
//
//    @PostMapping("/update-status")
//    @ResponseBody
//    public ResponseEntity<String> quickUpdateStatus(@RequestParam("id") Long id, @RequestParam("status") String status) {
//        try {
//            Patient patient = patientService.getPatientDetails(id);
//            if (patient != null) {
//                patient.setStatus(status);
//                patientService.updatePatient(id, patient);
//                return ResponseEntity.ok("Saved Successfully");
//            }
//            return ResponseEntity.status(404).body("Patient profile not found");
//        } catch (Exception e) {
//            return ResponseEntity.status(500).body("Error processing update: " + e.getMessage());
//        }
//    }
//
//    private String normalizeGenderToFullWord(String formInput) {
//        if (formInput == null) return "Other";
//        switch (formInput.trim().toUpperCase()) {
//            case "M":
//            case "MALE":
//                return "Male";
//            case "F":
//            case "FEMALE":
//                return "Female";
//            default:
//                return "Other";
//        }
//    }
//}

package com.clinic.controller;
 
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
 
import com.clinic.model.Patient;
import com.clinic.service.PatientService;
import jakarta.validation.Valid;
import com.clinic.repository.PatientRepository;
import com.clinic.repository.InsuranceRepository;
import com.clinic.model.Insurance;
import com.clinic.exception.PatientValidationException;
import com.clinic.exception.BusinessException;
 
@Controller
@RequestMapping("/patientsui")
public class PatientController {
	
    private final PatientRepository patientRepository;
    private final PatientService patientService;
    private final InsuranceRepository insuranceRepository;
 
    @Autowired
    public PatientController(PatientService patientService, PatientRepository patientRepository, InsuranceRepository insuranceRepository) {
        this.patientService = patientService;
        this.patientRepository = patientRepository;
        this.insuranceRepository = insuranceRepository;
    }
     
    @GetMapping("/list")
    public String listPatients(Model model) {
        List<Patient> patients = patientService.getAllPatients();
        model.addAttribute("patients", patients);
        
        if (!model.containsAttribute("patient")) {
            model.addAttribute("patient", new Patient());
        }
        List<Insurance> insuranceList = insuranceRepository.findAll();
        model.addAttribute("insuranceList", insuranceList);
        return "receptionist_pages/dashboard";
    }
 
    @GetMapping("/search")
    public String searchPatients(@RequestParam(value = "searchTerm", required = false) String searchTerm, Model model) {
        List<Patient> searchResults = patientService.searchPatients(searchTerm);
        model.addAttribute("patients", searchResults);
        model.addAttribute("searchTerm", searchTerm);
        
        if (!model.containsAttribute("patient")) {
            model.addAttribute("patient", new Patient());
        }
        return "receptionist_pages/dashboard";
    }
 
    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        if (!model.containsAttribute("patient")) {
            model.addAttribute("patient", new Patient());
        }
        List<Insurance> insuranceList = insuranceRepository.findAll();
        model.addAttribute("insuranceList", insuranceList);
        return "receptionist_pages/register-patient";
    }
    
    @GetMapping("/next-mrn")
    @ResponseBody
    public String getNextMrn() {
        return patientService.getNextMedicalRecordNumber();
    }
 
    @PostMapping("/register")
    public String processRegistrationForm(@Valid @ModelAttribute("patient") Patient incomingFormValues, BindingResult result, Model model) {
        incomingFormValues.setGender(normalizeGenderToFullWord(incomingFormValues.getGender()));
        if (incomingFormValues.getStatus() == null || incomingFormValues.getStatus().isEmpty()) {
            incomingFormValues.setStatus("ACTIVE");
        }
        if ("Yes".equalsIgnoreCase(incomingFormValues.getInsured()) && incomingFormValues.getPrimaryInsuranceId() != null) {
            Insurance insurance = insuranceRepository.findById(incomingFormValues.getPrimaryInsuranceId()).orElse(null);
            if (insurance != null) {
                incomingFormValues.setInsuranceAmount(insurance.getCoverageAmount());
                incomingFormValues.setInsuranceName(insurance.getInsurerName()); 
            }
        } else {
            incomingFormValues.setPrimaryInsuranceId(null);
            incomingFormValues.setInsuranceAmount(java.math.BigDecimal.ZERO);
            incomingFormValues.setInsuranceName(null);
        }
        
        if (result.hasErrors()) {
           
            model.addAttribute("errorMessage", "Form Validation Failed: " + result.getFieldError().getDefaultMessage());
            model.addAttribute("insuranceList", insuranceRepository.findAll());
            model.addAttribute("patients", patientService.getAllPatients());
            model.addAttribute("showModal", true);
            return "receptionist_pages/dashboard";
        }
 
        try {
            patientService.registerPatient(incomingFormValues);
        } catch (PatientValidationException | BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("insuranceList", insuranceRepository.findAll());
            model.addAttribute("patients", patientService.getAllPatients());
            model.addAttribute("showModal", true);
            return "receptionist_pages/dashboard";
        }
 
        return "redirect:/patientsui/list";
    }
    
    @GetMapping("/insurance/coverage/{id}")
    @ResponseBody
    public ResponseEntity<?> getInsuranceCoverage(@PathVariable("id") Long id) {
        Insurance insurance = insuranceRepository.findById(id).orElse(null);
        if (insurance == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok().body(java.util.Map.of("coverageAmount", insurance.getCoverageAmount()));
    }
 
//    @PostMapping("/save")
//    public String savePatient(@Valid @ModelAttribute("patient") Patient patient, BindingResult result, Model model) {
//        if (result.hasErrors()) {
//            model.addAttribute("errorMessage", "Validation Failed: " + result.getFieldError().getDefaultMessage());
//            return "register-patient";
//        }
//        
//        patient.setGender(normalizeGenderToFullWord(patient.getGender()));
//        
//        try {
//            patientService.registerPatient(patient);
//        } catch (PatientValidationException | BusinessException ex) {
//            List<Insurance> insuranceList = insuranceRepository.findAll();
//            model.addAttribute("insuranceList", insuranceList);
//            model.addAttribute("errorMessage", ex.getMessage());
//            return "receptionist_pages/register-patient";
//        }
//        return "redirect:/patientsui/list";
//    }
 
    @GetMapping("/view/{id}")
    public String getPatientDetails(@PathVariable("id") Long id, Model model) {
        Patient patient = patientService.getPatientDetails(id);
        model.addAttribute("patient", patient);
        return "receptionist_pages/patient-details";
    }
 
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        Patient patient = patientService.getPatientDetails(id);
        model.addAttribute("patient", patient);
        List<Insurance> insuranceList = insuranceRepository.findAll();
        model.addAttribute("insuranceList", insuranceList);
        return "receptionist_pages/edit-patient";
    }
 
    @PostMapping("/update/{id}")
    public String updatePatient(@PathVariable("id") Long id,
                                @Valid @ModelAttribute("patient") Patient patient,
                                BindingResult result, Model model) {
        if (result.hasErrors()) {
            patient.setPatientId(id);
            model.addAttribute("errorMessage", "Update Validation Failed: " + result.getFieldError().getDefaultMessage());
            return "receptionist_pages/edit-patient";
        }
        patient.setGender(normalizeGenderToFullWord(patient.getGender()));
        if ("Yes".equalsIgnoreCase(patient.getInsured()) && patient.getPrimaryInsuranceId() != null) {
            Insurance insurance = insuranceRepository.findById(patient.getPrimaryInsuranceId()).orElse(null);
            if (insurance != null) {
                patient.setInsuranceAmount(insurance.getCoverageAmount());
                patient.setInsuranceName(insurance.getInsurerName());
            }
        } else {
            patient.setPrimaryInsuranceId(null);
            patient.setInsuranceAmount(java.math.BigDecimal.ZERO);
            patient.setInsuranceName(null);
        }
 
        try {
            patientService.updatePatient(id, patient);
        } catch (PatientValidationException | BusinessException ex) {
            List<Insurance> insuranceList = insuranceRepository.findAll();
            model.addAttribute("insuranceList", insuranceList);
            model.addAttribute("errorMessage", ex.getMessage());
            return "receptionist_pages/edit-patient";
        }
        return "redirect:/patientsui/list";
    }
 
    @PostMapping("/update-status")
    @ResponseBody
    public ResponseEntity<String> quickUpdateStatus(@RequestParam("id") Long id, @RequestParam("status") String status) {
        try {
            Patient patient = patientService.getPatientDetails(id);
            if (patient != null) {
                patient.setStatus(status);
                patientService.updatePatient(id, patient);
                return ResponseEntity.ok("Saved Successfully");
            }
            return ResponseEntity.status(404).body("Patient profile not found");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error processing update: " + e.getMessage());
        }
    }
 
    private String normalizeGenderToFullWord(String formInput) {
        if (formInput == null) return "Other";
        switch (formInput.trim().toUpperCase()) {
            case "M":
            case "MALE":
                return "Male";
            case "F":
            case "FEMALE":
                return "Female";
            default:
                return "Other";
        }
    }
}