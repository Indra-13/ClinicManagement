package com.clinic.repository;

import com.clinic.model.Medication;
import com.clinic.model.MedicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MedicationRepository extends JpaRepository<Medication, Long> {
    
   
    List<Medication> findByStatus(MedicationStatus status);

   
    Medication findByNdcCode(String ndcCode);

    
    List<Medication> findByNameContainingIgnoreCase(String name);
}