
package com.example.datlichkhambenh.controllers;

import com.example.datlichkhambenh.entities.Account;
import com.example.datlichkhambenh.repositories.AppointmentRepository;
import com.example.datlichkhambenh.repositories.AccountRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;


@Controller
public class MyAppointmentsController {

    private final AppointmentRepository appointmentRepository;
    private final AccountRepository accountRepository;

    public MyAppointmentsController(
            AppointmentRepository appointmentRepository,
            AccountRepository accountRepository) {
        this.appointmentRepository = appointmentRepository;
        this.accountRepository = accountRepository;
    }

    @GetMapping("/my-appointments")
    public String myAppointments(
            Authentication authentication, Model model) {

    	if (authentication == null || !authentication.isAuthenticated()) {
    	    return "redirect:/login";
    	}

    	if (!authentication.getAuthorities().contains(
    	        new SimpleGrantedAuthority("ROLE_Patient"))) {
    	    return "redirect:/";
    	}

        Account patient = accountRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                    new RuntimeException("Không tìm thấy tài khoản"));

        model.addAttribute("appointments",
                appointmentRepository
                    .findByPatient_IdOrderByDateDescTimeDesc(
                        patient.getId()));

        return "my-appointments";
    }
}
