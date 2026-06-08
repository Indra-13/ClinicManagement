//package com.clinic.repository;
//
//import com.clinic.model.Patient;
//import java.util.List;
//import java.util.Optional;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.stereotype.Repository;
//
//@Repository
//public interface PatientRepository extends JpaRepository<Patient, Long> {
//	
//    Optional<Patient> findByMedicalRecordNumber(String medicalRecordNumber);
//    
//    long countByStatus(String status);
//    
//    List<Patient> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(String firstName, String lastName);
//}
package com.clinic.repository;
 
import com.clinic.model.Patient;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
 
@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {
    Optional<Patient> findByMedicalRecordNumber(String medicalRecordNumber);
    long countByStatus(String status);
    
    // Check if phone or email already exist to trigger custom validation exceptions
    boolean existsByPhone(String phone);
    boolean existsByEmail(String email);
    Patient findByPhone(String phone);
    
    // Optimized DB-level searching
    List<Patient> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(String firstName, String lastName);
}