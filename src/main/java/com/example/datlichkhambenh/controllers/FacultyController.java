
package com.example.datlichkhambenh.controllers;

import com.example.datlichkhambenh.repositories.FacultyRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class FacultyController {

    private final FacultyRepository facultyRepository;

    public FacultyController(FacultyRepository facultyRepository) {
        this.facultyRepository = facultyRepository;
    }

    @GetMapping("/faculties")
    public String faculties(Model model) {
        model.addAttribute("faculties", facultyRepository.findAll());
        return "faculties";
    }
}
