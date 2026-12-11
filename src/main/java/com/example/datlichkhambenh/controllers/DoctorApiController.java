
package com.example.datlichkhambenh.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.datlichkhambenh.entities.Account;
import com.example.datlichkhambenh.repositories.AccountRepository;

@RestController
@RequestMapping("/api")
public class DoctorApiController {

    private final AccountRepository accountRepository;

    public DoctorApiController(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @GetMapping("/doctors")
    public List<Map<String, Object>> getDoctors(
            @RequestParam("facultyId") Integer facultyId) {

        List<Account> doctors =
                accountRepository.findByFaculty_IdAndRole_Name(
                        facultyId, "Doctor");

        return doctors.stream()
                .map(doctor -> Map.<String, Object>of(
                        "id", doctor.getId(),
                        "fullName", doctor.getFullName()))
                .toList();
    }
}
