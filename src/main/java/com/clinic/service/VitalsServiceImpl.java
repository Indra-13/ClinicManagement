package com.clinic.service;

import com.clinic.model.Vitals;
import com.clinic.repository.VitalsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class VitalsServiceImpl implements VitalsService {

    @Autowired
    private VitalsRepository vitalsRepo;

    @Override
    @Transactional
    public Vitals recordVitals(Vitals vitals) {
       
        return vitalsRepo.save(vitals);
    }

    @Override
    public List<Vitals> getVitalsHistoryByPatientId(Long patientId) {
        return vitalsRepo.findByPatientIdOrderByVitalsIdDesc(patientId);
    }
}