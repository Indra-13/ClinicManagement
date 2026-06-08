package com.clinic.service; 

import com.clinic.model.Appointment;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import com.clinic.model.ClinicalNote;
import com.clinic.repository.AppointmentRepository;
import com.clinic.repository.ClinicalNoteRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ClinicalNotesService {

    private final AppointmentRepository appointmentRepository;
    private final ClinicalNoteRepository clinicalNoteRepository;
    
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public ClinicalNotesService(AppointmentRepository appointmentRepository, 
                                ClinicalNoteRepository clinicalNoteRepository) {
        this.appointmentRepository = appointmentRepository;
        this.clinicalNoteRepository = clinicalNoteRepository;
    }

    public List<Appointment> getAppointmentsByTab(String tab) {
        List<Appointment> doctorFinishedAppts = appointmentRepository.findAll().stream()
                .filter(a -> a.getStatus() != null && a.getStatus().name().equalsIgnoreCase("COMPLETED"))
                .collect(Collectors.toList());

        if ("completed".equalsIgnoreCase(tab)) {
            return doctorFinishedAppts.stream()
                    .filter(a -> {
                        Long realEncounterId = findRealEncounterId(a.getAppointmentId(), a.getPatientId());
                        return realEncounterId != null && clinicalNoteRepository.findByEncounterId(realEncounterId).isPresent();
                    })
                    .collect(Collectors.toList());
        }

        return doctorFinishedAppts.stream()
                .filter(a -> {
                    Long realEncounterId = findRealEncounterId(a.getAppointmentId(), a.getPatientId());
                    return realEncounterId == null || clinicalNoteRepository.findByEncounterId(realEncounterId).isEmpty();
                })
                .collect(Collectors.toList());
    }

   
    public Long findRealEncounterId(Long appointmentId, Long patientId) {
        
        String sql = "SELECT encounter_id FROM encounter WHERE appointment_id = ? AND patient_id = ? LIMIT 1";
        List<Long> ids = jdbcTemplate.query(sql, (rs, rowNum) -> rs.getLong("encounter_id"), appointmentId, patientId);
        if (!ids.isEmpty()) {
            return ids.get(0);
        }
        return null;
    }

    @Transactional
    public void saveNurseNote(Long appointmentId, Long patientId, String noteText, Long authorId) {
        
        Long resolvedEncounterId = findRealEncounterId(appointmentId, patientId);
        
        if (resolvedEncounterId == null) {
          
            resolvedEncounterId = appointmentId; 
        }

        ClinicalNote note = clinicalNoteRepository.findByEncounterId(resolvedEncounterId)
                .orElse(new ClinicalNote());
        
        note.setEncounterId(resolvedEncounterId);
        note.setNoteText(noteText);
        note.setAuthorId(authorId); 
        
        clinicalNoteRepository.save(note);
    }

    public ClinicalNote getNoteByEncounter(Long appointmentId, Long patientId) {
        Long resolvedId = findRealEncounterId(appointmentId, patientId);
        if (resolvedId == null) return null;
        return clinicalNoteRepository.findByEncounterId(resolvedId).orElse(null);
    }
    
    @Transactional
    public void ensureMasterEncounterExists(Long appointmentId, Long patientId, Long providerId) {
        Long safeProviderId = (providerId != null) ? providerId : 1L;
        
        String checkRelationSql = "SELECT encounter_id FROM encounter WHERE appointment_id = ? AND patient_id = ? ORDER BY encounter_date DESC LIMIT 1";
        List<Long> activeIds = jdbcTemplate.query(checkRelationSql, (rs, rowNum) -> rs.getLong("encounter_id"), appointmentId, patientId);
        
        if (!activeIds.isEmpty()) {
            return; 
        }
        
        try {
            String insertSql = "INSERT INTO encounter (appointment_id, patient_id, provider_id, encounter_date) VALUES (?, ?, ?, NOW())";
            jdbcTemplate.update(insertSql, appointmentId, patientId, safeProviderId);
        } catch (Exception e) {
           
            e.printStackTrace();
        }
    }
}