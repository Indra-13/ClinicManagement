//package com.clinic.exception;
//
//import java.util.Map;
//
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.ExceptionHandler;
//import org.springframework.web.bind.annotation.RestControllerAdvice;
//
//@RestControllerAdvice
//public class GlobalExceptionHandler {
//
//    @ExceptionHandler(BusinessException.class)
//    public ResponseEntity<?> handleBusinessException(BusinessException ex) {
//        return ResponseEntity
//                .status(HttpStatus.CONFLICT)
//                .body(Map.of(
//                    "status", 409,
//                    "message", ex.getMessage()
//                ));
//    }
//    @ExceptionHandler(PatientValidationException.class)
//    public ResponseEntity<?> handlePatientValidationException(PatientValidationException ex) {
//        return ResponseEntity
//                .status(HttpStatus.BAD_REQUEST)
//                .body(Map.of(
//                    "status", 400,
//                    "message", ex.getMessage()
//                ));
//    }
//    @ExceptionHandler(AppointmentValidationException.class)
//    public ResponseEntity<?> handleAppointmentValidationException(AppointmentValidationException ex) {
//        return ResponseEntity
//                .status(HttpStatus.BAD_REQUEST)
//                .body(Map.of(
//                    "status", 400,
//                    "message", ex.getMessage()
//                ));
//    }
//}

package com.clinic.exception;
 
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;
 
import com.clinic.model.Patient;
import com.clinic.repository.InsuranceRepository;
import com.clinic.service.PatientService;
 
@ControllerAdvice
public class GlobalExceptionHandler {
 
    @Autowired
    private PatientService patientService;
    
    @Autowired
    private InsuranceRepository insuranceRepository;
 
    @ExceptionHandler(BusinessException.class)
    public ModelAndView handleBusinessException(BusinessException ex) {
        ModelAndView modelAndView = new ModelAndView("dashboard");
        modelAndView.setStatus(HttpStatus.CONFLICT);
        
        modelAndView.addObject("patients", patientService.getAllPatients());
        modelAndView.addObject("insuranceList", insuranceRepository.findAll());
        modelAndView.addObject("patient", new Patient()); // Guard: Binds blank form backing object to prevent UI parsing crash
        
        modelAndView.addObject("errorMessage", ex.getMessage());
        return modelAndView;
    }
 
    @ExceptionHandler(PatientValidationException.class)
    public ModelAndView handlePatientValidationException(PatientValidationException ex) {
        ModelAndView modelAndView = new ModelAndView("dashboard");
        modelAndView.setStatus(HttpStatus.BAD_REQUEST);
        
        modelAndView.addObject("patients", patientService.getAllPatients());
        modelAndView.addObject("insuranceList", insuranceRepository.findAll());
        modelAndView.addObject("patient", new Patient()); // Guard: Binds blank form backing object to prevent UI parsing crash
        
        modelAndView.addObject("errorMessage", ex.getMessage());
        return modelAndView;
    }
 
    @ExceptionHandler(AppointmentValidationException.class)
    public ModelAndView handleAppointmentValidationException(AppointmentValidationException ex) {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setStatus(HttpStatus.BAD_REQUEST);
        modelAndView.setViewName("error");
        
        modelAndView.addObject("status", 400);
        modelAndView.addObject("message", ex.getMessage());
        
        return modelAndView;
    }
}