
package com.example.datlichkhambenh.controllers;

import com.example.datlichkhambenh.entities.Account;
import com.example.datlichkhambenh.entities.Appointment;
import com.example.datlichkhambenh.repositories.AccountRepository;
import com.example.datlichkhambenh.repositories.AppointmentRepository;
import com.example.datlichkhambenh.repositories.FacultyRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.LocalTime;

@Controller
public class BookingController {

    private final FacultyRepository facultyRepository;
    private final AccountRepository accountRepository;
    private final AppointmentRepository appointmentRepository;

    public BookingController(
            FacultyRepository facultyRepository,
            AccountRepository accountRepository,
            AppointmentRepository appointmentRepository) {
        this.facultyRepository = facultyRepository;
        this.accountRepository = accountRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @GetMapping("/booking")
    public String showBookingForm(Model model) {
        model.addAttribute("faculties", facultyRepository.findAll());
        return "booking";
    }

    @PostMapping("/booking")
    public String bookAppointment(
            Authentication authentication,
            @RequestParam("doctorId") Integer doctorId,
            @RequestParam("date") LocalDate date,
            @RequestParam("time") LocalTime time,
            @RequestParam("content") String content,
            Model model) {

        Account patient = accountRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                    new RuntimeException("Không tìm thấy tài khoản"));

        Account doctor = accountRepository.findById(doctorId)
                .orElseThrow(() ->
                    new RuntimeException("Không tìm thấy bác sĩ"));

        if (!"Patient".equals( patient.getRole().getName())
                || !"Doctor".equals(doctor.getRole().getName())) {
            return "redirect:/";
        }

        if (date.isBefore(LocalDate.now())) {
            model.addAttribute("error", "Ngày khám không được ở trong quá khứ.");
            model.addAttribute("faculties", facultyRepository.findAll());
            return "booking";
        }

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setDate(date);
        appointment.setTime(time);
        appointment.setContent(content);

        appointmentRepository.save(appointment);

        return "redirect:/account?bookingSuccess";
    }
}
