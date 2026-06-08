package com.clinic.repository;
 
import com.clinic.model.Appointment;
import com.clinic.dto.AppointmentDashboardDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
 
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    
    
    List<Appointment> findByProviderId(Long providerId);

  
    List<Appointment> findByPatientId(Long patientId);

   
    @Query("SELECT a FROM Appointment a WHERE a.appointmentDateTime BETWEEN :start AND :end ORDER BY a.appointmentDateTime ASC")
    List<Appointment> findAppointmentsForToday(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    
    @Query("SELECT a FROM Appointment a WHERE a.appointmentDateTime < :startOfDay ORDER BY a.appointmentDateTime DESC")
    List<Appointment> findPastAppointments(@Param("startOfDay") LocalDateTime startOfDay);

   
    @Query("SELECT a FROM Appointment a WHERE a.appointmentDateTime > :endOfDay ORDER BY a.appointmentDateTime ASC")
    List<Appointment> findFutureAppointments(@Param("endOfDay") LocalDateTime endOfDay);

   
    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.appointmentDateTime BETWEEN :start AND :end")
    long countAppointmentsForToday(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

   
    @Query("SELECT DAYOFWEEK(a.appointmentDateTime), COUNT(a) FROM Appointment a " +
           "WHERE a.appointmentDateTime >= :startOfWeek GROUP BY DAYOFWEEK(a.appointmentDateTime)")
    List<Object[]> countAppointmentsByDayOfWeek(@Param("startOfWeek") LocalDateTime startOfWeek);


   
    @Query("SELECT a FROM Appointment a WHERE a.patientId = :patientId AND a.appointmentDateTime BETWEEN :start AND :end ORDER BY a.appointmentDateTime ASC")
    List<Appointment> findAppointmentsForTodayByPatientId(@Param("patientId") Long patientId, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT a FROM Appointment a WHERE a.patientId = :patientId AND a.appointmentDateTime > :endOfDay ORDER BY a.appointmentDateTime ASC")
    List<Appointment> findFutureAppointmentsByPatientId(@Param("patientId") Long patientId, @Param("endOfDay") LocalDateTime endOfDay);

   
    @Query("SELECT a FROM Appointment a WHERE a.patientId = :patientId AND a.appointmentDateTime < :startOfDay ORDER BY a.appointmentDateTime DESC")
    List<Appointment> findPastAppointmentsByPatientId(@Param("patientId") Long patientId, @Param("startOfDay") LocalDateTime startOfDay);
    
    @Query("SELECT a FROM Appointment a WHERE CAST(a.appointmentDateTime AS localdate) = :today AND a.status = :status")
    List<Appointment> findByAppointmentDateAndStatus(@Param("today") LocalDate today, @Param("status") Appointment.Status status);

   
    @Query("SELECT a FROM Appointment a WHERE CAST(a.appointmentDateTime AS localdate) = :today AND a.status = :status " +
           "AND (CAST(a.patientId AS string) LIKE %:query% OR CAST(a.providerId AS string) LIKE %:query%)")
    List<Appointment> findTodayScheduledWithSearch(@Param("today") LocalDate today, 
                                                   @Param("status") Appointment.Status status, 
                                                   @Param("query") String query);
    
 
    @Query("SELECT a FROM Appointment a WHERE a.providerId = :providerId " +
           "AND a.appointmentDateTime >= :start AND a.appointmentDateTime <= :end")
    List<Appointment> findByProviderAndDateRange(
        @Param("providerId") Long providerId, 
        @Param("start") LocalDateTime start, 
        @Param("end") LocalDateTime end
    );

    @Query("SELECT a FROM Appointment a WHERE a.providerId = :providerId " +
           "AND a.appointmentDateTime > :targetDateTime")
    List<Appointment> findFutureByProvider(
        @Param("providerId") Long providerId, 
        @Param("targetDateTime") LocalDateTime targetDateTime
    );

    @Query("SELECT a FROM Appointment a WHERE a.providerId = :providerId " +
           "AND a.appointmentDateTime < :targetDateTime")
    List<Appointment> findPastByProvider(
        @Param("providerId") Long providerId, 
        @Param("targetDateTime") LocalDateTime targetDateTime
    );

   
    @Query("SELECT new com.clinic.dto.AppointmentDashboardDto(" +
           "  a.appointmentId, " +
           "  a.appointmentDateTime, " +
           "  a.patientId, " +
           "  CONCAT(p.firstName, ' ', p.lastName), " +
           "  CAST(a.status AS string), " +
           "  (SELECT MAX(e.encounterId) FROM Encounter e WHERE e.patientId = a.patientId AND e.providerId = a.providerId), " +
           "  a.visitType " +
           ") " +
           "FROM Appointment a " +
           "JOIN Patient p ON a.patientId = p.patientId " +
           "WHERE a.providerId = :providerId " +
           "AND a.appointmentDateTime >= :start " +
           "AND a.appointmentDateTime <= :end " +
           "ORDER BY a.appointmentDateTime ASC")
    List<AppointmentDashboardDto> findProviderDeskDashboardData(
        @Param("providerId") Long providerId, 
        @Param("start") LocalDateTime start, 
        @Param("end") LocalDateTime end
    );

   
    @Query(value = "SELECT * FROM appointment a WHERE a.provider_id = :providerId AND a.status <> 'CANCELLED' AND (a.appointment_date_time < :endTime AND DATE_ADD(a.appointment_date_time, INTERVAL a.duration_minutes MINUTE) > :startTime)", nativeQuery = true)
    List<Appointment> findOverlappingAppointmentsForProvider(
        @Param("providerId") Long providerId,
        @Param("startTime") java.time.LocalDateTime startTime,
        @Param("endTime") java.time.LocalDateTime endTime
    );

    
    @Query(value = "SELECT DISTINCT a.provider_id FROM appointment a WHERE a.status <> 'CANCELLED' AND (a.appointment_date_time < :end AND DATE_ADD(a.appointment_date_time, INTERVAL a.duration_minutes MINUTE) > :start)", nativeQuery = true)
    List<Long> findBusyProviderIds(@Param("start") java.time.LocalDateTime start, @Param("end") java.time.LocalDateTime end);

    
    @Query(value = "SELECT DISTINCT a.provider_id FROM appointment a WHERE a.status <> 'CANCELLED' AND a.appointment_id <> :excludeId AND (a.appointment_date_time < :end AND DATE_ADD(a.appointment_date_time, INTERVAL a.duration_minutes MINUTE) > :start)", nativeQuery = true)
    List<Long> findBusyProviderIdsExcludingAppointment(@Param("start") java.time.LocalDateTime start, @Param("end") java.time.LocalDateTime end, @Param("excludeId") Long excludeId);
}