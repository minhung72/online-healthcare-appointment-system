
package com.example.datlichkhambenh.controllers;

import com.example.datlichkhambenh.entities.Account;
import com.example.datlichkhambenh.entities.Faculty;
import com.example.datlichkhambenh.repositories.AccountRepository;
import com.example.datlichkhambenh.repositories.FacultyRepository;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class DoctorController {

    private final AccountRepository accountRepository;
    private final FacultyRepository facultyRepository;

    public DoctorController(
            AccountRepository accountRepository,
            FacultyRepository facultyRepository) {
        this.accountRepository = accountRepository;
        this.facultyRepository = facultyRepository;
    }

    @GetMapping("/faculties/{id}/doctors")
    public String doctors(
            @PathVariable("id") Integer facultyId,
            Model model) {

        Faculty faculty = facultyRepository.findById(facultyId)
                .orElse(null);

        if (faculty == null) {
            return "redirect:/faculties";
        }

        List<Account> doctors =
                accountRepository.findByFaculty_IdAndRole_Name(
                        facultyId, "Doctor");

        model.addAttribute("faculty", faculty);
        model.addAttribute("doctors", doctors);

        return "doctors";
    }
}
