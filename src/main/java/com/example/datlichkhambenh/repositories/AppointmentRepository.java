
package com.example.datlichkhambenh.repositories;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.datlichkhambenh.entities.Appointment;

public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {

    List<Appointment> findByPatient_IdOrderByDateDescTimeDesc(Integer patientId);

    List<Appointment> findByDoctor_IdOrderByDateDescTimeDesc(Integer doctorId);

    List<Appointment> findByPatient_IdAndDateBetweenOrderByDateDescTimeDesc(
            Integer patientId, LocalDate startDate, LocalDate endDate);

    List<Appointment> findByDoctor_IdAndDateBetweenOrderByDateDescTimeDesc(
            Integer doctorId, LocalDate startDate, LocalDate endDate);
    List<Appointment> findAllByOrderByDateDescTimeDesc();
    List<Appointment> findByDoctor_Faculty_IdAndDateBetweenOrderByDateDescTimeDesc(
            Integer facultyId, LocalDate startDate, LocalDate endDate);
    boolean existsByDoctor_Id(Integer doctorId);
}
