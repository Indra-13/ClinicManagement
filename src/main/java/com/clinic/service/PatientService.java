//package com.clinic.service;
//
//import com.clinic.model.Patient;
//import com.clinic.repository.PatientRepository;
//import com.clinic.exception.PatientValidationException;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//import java.util.List;
//
//@Service
//public class PatientService {
//
//    private final PatientRepository patientRepository;
//
//    public PatientService(PatientRepository patientRepository) {
//        this.patientRepository = patientRepository;
//    }
//
//   
//    public String getNextMedicalRecordNumber() {
//        List<Patient> allPatients = patientRepository.findAll();
//        int max = 99;
//        for (Patient p : allPatients) {
//            String mrn = p.getMedicalRecordNumber();
//            if (mrn != null && mrn.startsWith("MRN")) {
//                try {
//                    int num = Integer.parseInt(mrn.substring(3));
//                    if (num > max) max = num;
//                } catch (NumberFormatException ignored) {}
//            }
//        }
//        return "MRN" + (max + 1);
//    }
//
//    @Transactional
//    public Patient registerPatient(Patient patient) {
//       
//        if (patient.getStatus() == null || patient.getStatus().trim().isEmpty()) {
//            patient.setStatus("ACTIVE");
//        }
//        
//        if (patient.getInsuranceAmount() == null) {
//            patient.setInsuranceAmount(java.math.BigDecimal.ZERO);
//        }
//        
//        if (patient.getMedicalRecordNumber() == null || patient.getMedicalRecordNumber().isEmpty()) {
//            patient.setMedicalRecordNumber(getNextMedicalRecordNumber());
//        }
//        return patientRepository.save(patient);
//    }
//
//    @Transactional
//    public Patient updatePatient(Long id, Patient updatedPatient) {
//        return patientRepository.findById(id).map(patient -> {
//            patient.setMedicalRecordNumber(updatedPatient.getMedicalRecordNumber());
//            patient.setFirstName(updatedPatient.getFirstName());
//            patient.setLastName(updatedPatient.getLastName());
//            patient.setDateOfBirth(updatedPatient.getDateOfBirth());
//            patient.setGender(updatedPatient.getGender());
//            patient.setPhone(updatedPatient.getPhone());
//            patient.setEmail(updatedPatient.getEmail());
//            patient.setAddress(updatedPatient.getAddress());
//            patient.setStatus(updatedPatient.getStatus());
//            patient.setInsured(updatedPatient.getInsured());
//            patient.setPrimaryInsuranceId(updatedPatient.getPrimaryInsuranceId());
//            patient.setInsuranceAmount(updatedPatient.getInsuranceAmount() != null ? updatedPatient.getInsuranceAmount() : java.math.BigDecimal.ZERO);
//            patient.setInsuranceName(updatedPatient.getInsuranceName());
//            return patientRepository.save(patient);
//        }).orElseThrow(() -> new PatientValidationException("Patient not found"));
//    }
//
//    public Patient getPatientDetails(Long id) {
//        return patientRepository.findById(id)
//                .orElseThrow(() -> new PatientValidationException("Patient not found"));
//    }
//
//   
//    public List<Patient> searchPatients(String name) {
//        if (name == null || name.trim().isEmpty()) {
//            return patientRepository.findAll();
//        }
//
//        String cleanSearch = name.trim();
//
//       
//        if (cleanSearch.matches("\\d+")) {
//            Long id = Long.parseLong(cleanSearch);
//            return patientRepository.findById(id).map(List::of).orElse(List.of());
//        }
//
//        
//        return patientRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(cleanSearch, cleanSearch);
//    }
//
//    public List<Patient> getAllPatients() {
//        return patientRepository.findAll();
//    }
//}
package com.clinic.service;
 
import com.clinic.model.Patient;
import com.clinic.repository.PatientRepository;
import com.clinic.exception.PatientValidationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
 
@Service
public class PatientService {
 
    private final PatientRepository patientRepository;
 
    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }
 
    /**
     * Returns the next available Medical Record Number (MRN)
     */
    public String getNextMedicalRecordNumber() {
        List<Patient> allPatients = patientRepository.findAll();
        int max = 99;
        for (Patient p : allPatients) {
            String mrn = p.getMedicalRecordNumber();
            if (mrn != null && mrn.startsWith("MRN")) {
                try {
                    int num = Integer.parseInt(mrn.substring(3));
                    if (num > max) max = num;
                } catch (NumberFormatException ignored) {}
            }
        }
        return "MRN" + (max + 1);
    }
 
    @Transactional
    public Patient registerPatient(Patient patient) {
       
        if (patient.getPhone() != null && patientRepository.existsByPhone(patient.getPhone())) {
            throw new PatientValidationException("Registration Refused: A patient profile with this phone number is already registered.");
        }
        
        if (patient.getEmail() != null && !patient.getEmail().trim().isEmpty() && patientRepository.existsByEmail(patient.getEmail())) {
            throw new PatientValidationException("Registration Refused: A patient profile with this email address is already registered.");
        }
 
        if (patient.getStatus() == null || patient.getStatus().trim().isEmpty()) {
            patient.setStatus("ACTIVE");
        }
        if (patient.getInsuranceAmount() == null) {
            patient.setInsuranceAmount(java.math.BigDecimal.ZERO);
        }
        if (patient.getMedicalRecordNumber() == null || patient.getMedicalRecordNumber().isEmpty()) {
            patient.setMedicalRecordNumber(getNextMedicalRecordNumber());
        }
        return patientRepository.save(patient);
    }
 
    @Transactional
    public Patient updatePatient(Long id, Patient updatedPatient) {
        return patientRepository.findById(id).map(patient -> {
          
            Patient duplicatePhone = patientRepository.findByPhone(updatedPatient.getPhone());
            if (duplicatePhone != null && !duplicatePhone.getPatientId().equals(id)) {
                throw new PatientValidationException("Update Failed: Phone number is already assigned to a different active profile.");
            }
 
            patient.setMedicalRecordNumber(updatedPatient.getMedicalRecordNumber());
            patient.setFirstName(updatedPatient.getFirstName());
            patient.setLastName(updatedPatient.getLastName());
            patient.setDateOfBirth(updatedPatient.getDateOfBirth());
            patient.setEmail(updatedPatient.getEmail());
            patient.setGender(updatedPatient.getGender());
            patient.setAddress(updatedPatient.getAddress());
            patient.setStatus(updatedPatient.getStatus());
            patient.setInsured(updatedPatient.getInsured());
            patient.setInsuranceName(updatedPatient.getInsuranceName());
            patient.setPrimaryInsuranceId(updatedPatient.getPrimaryInsuranceId());
            patient.setInsuranceAmount(updatedPatient.getInsuranceAmount() != null ? updatedPatient.getInsuranceAmount() : java.math.BigDecimal.ZERO);
            return patientRepository.save(patient);
        }).orElseThrow(() -> new PatientValidationException("Patient system modification error: Profile target matching reference ID not found."));
    }
 
    public Patient getPatientDetails(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new PatientValidationException("Patient record profile not found."));
    }
 
    public List<Patient> searchPatients(String name) {
        if (name == null || name.trim().isEmpty()) {
            return patientRepository.findAll();
        }
        String cleanSearch = name.trim();
        if (cleanSearch.matches("\\d+")) {
            Long id = Long.parseLong(cleanSearch);
            return patientRepository.findById(id).map(List::of).orElse(List.of());
        }
        return patientRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(cleanSearch, cleanSearch);
    }
 
    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }
}