package com.clinic.repository;

import com.clinic.model.MedicationStock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MedicationStockRepository extends JpaRepository<MedicationStock, Long> {
    
   
    List<MedicationStock> findByMedicationId(Long medicationId);

    
    MedicationStock findFirstByMedicationId(Long medicationId);

    
    @Query("SELECT COUNT(ms) FROM MedicationStock ms WHERE ms.quantityOnHand <= ms.reorderLevel")
    long countLowStockMedications();
}