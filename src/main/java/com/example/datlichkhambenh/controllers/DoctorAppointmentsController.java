
package com.example.datlichkhambenh.controllers;

import com.example.datlichkhambenh.entities.Account;
import com.example.datlichkhambenh.repositories.AccountRepository;
import com.example.datlichkhambenh.repositories.AppointmentRepository;

import java.time.LocalDate;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class DoctorAppointmentsController {

    private final AppointmentRepository appointmentRepository;
    private final AccountRepository accountRepository;

    public DoctorAppointmentsController(
            AppointmentRepository appointmentRepository,
            AccountRepository accountRepository) {
        this.appointmentRepository = appointmentRepository;
        this.accountRepository = accountRepository;
    }

    @GetMapping("/doctor/appointments")
    public String doctorAppointments(
            Authentication authentication,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            Model model) {

    	if (authentication == null || !authentication.isAuthenticated()) {
    	    return "redirect:/login";
    	}

    	Account doctor = accountRepository
    	        .findByEmail(authentication.getName())
    	        .orElse(null);

    	if (doctor == null || doctor.getRole() == null
    	        || !"Doctor".equals(doctor.getRole().getName())) {
    	    return "redirect:/";
    	}

        if (startDate != null && endDate != null
                && startDate.isAfter(endDate)) {
            model.addAttribute("error",
                    "Ngày bắt đầu không được sau ngày kết thúc.");
            model.addAttribute("appointments",
                    appointmentRepository
                            .findByDoctor_IdOrderByDateDescTimeDesc(doctor.getId()));
        } else if (startDate != null && endDate != null) {
            model.addAttribute("appointments",
                    appointmentRepository
                            .findByDoctor_IdAndDateBetweenOrderByDateDescTimeDesc(
                                    doctor.getId(), startDate, endDate));
        } else {
            model.addAttribute("appointments",
                    appointmentRepository
                            .findByDoctor_IdOrderByDateDescTimeDesc(doctor.getId()));
        }

        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);

        return "doctor-appointments";
    }
}
