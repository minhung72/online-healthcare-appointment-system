
package com.example.datlichkhambenh.controllers;

import com.example.datlichkhambenh.entities.Account;
import com.example.datlichkhambenh.entities.Role;
import com.example.datlichkhambenh.repositories.AccountRepository;
import com.example.datlichkhambenh.repositories.RoleRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import jakarta.validation.Valid;

@Controller
public class RegisterController {

    private final AccountRepository accountRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public RegisterController(
            AccountRepository accountRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder) {
        this.accountRepository = accountRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("account", new Account());
        return "register";
    }

    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute("account") Account account,
            BindingResult result,
            String confirmPassword,
            Model model) {

        if (result.hasErrors()) {
            return "register";
        }

        if (accountRepository.existsByEmail(account.getEmail())) {
            model.addAttribute("error", "Email này đã được đăng ký!");
            return "register";
        }

        if (account.getPassword() == null
                || account.getPassword().length() < 6) {
            model.addAttribute("error",
                    "Mật khẩu phải có ít nhất 6 ký tự!");
            return "register";
        }

        if (confirmPassword == null
                || !account.getPassword().equals(confirmPassword)) {
            model.addAttribute("error",
                    "Mật khẩu xác nhận không khớp!");
            return "register";
        }

        Role patientRole = roleRepository.findByName("Patient")
                .orElse(null);

        if (patientRole == null) {
            model.addAttribute("error",
                    "Không tìm thấy quyền Patient trong database!");
            return "register";
        }

        account.setRole(patientRole);
        account.setFaculty(null);
        account.setPassword(
                passwordEncoder.encode(account.getPassword()));

        accountRepository.save(account);

        return "redirect:/login?registered";
    }
}
