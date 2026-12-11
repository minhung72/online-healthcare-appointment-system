
package com.example.datlichkhambenh.controllers;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import com.example.datlichkhambenh.entities.Account;
import com.example.datlichkhambenh.repositories.AccountRepository;

import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AccountController {

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    public AccountController(
            AccountRepository accountRepository,
            PasswordEncoder passwordEncoder) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private Account getCurrentAccount(Authentication authentication) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            return null;
        }

        return accountRepository
                .findByEmail(authentication.getName())
                .orElse(null);
    }

    @GetMapping("/account")
    public String account(Authentication authentication, Model model) {
        Account account = getCurrentAccount(authentication);

        if (account == null) {
            return "redirect:/login";
        }

        model.addAttribute("account", account);
        return "account";
    }

    // Cập nhật họ tên và ngày sinh
    @PostMapping("/account")
    public String updateAccount(
            Authentication authentication,
            @RequestParam("fullName") String fullName,
            @RequestParam(value = "dob", required = false) String dob,
            Model model) {

        Account account = getCurrentAccount(authentication);

        if (account == null) {
            return "redirect:/login";
        }

        if (fullName == null || fullName.trim().isEmpty()) {
            model.addAttribute("account", account);
            model.addAttribute("error", "Họ và tên không được để trống.");
            return "account";
        }

        if (fullName.trim().length() > 100) {
            model.addAttribute("account", account);
            model.addAttribute("error",
                    "Họ và tên không được vượt quá 100 ký tự.");
            return "account";
        }

        LocalDate dateOfBirth = null;

        if (dob != null && !dob.isBlank()) {
            try {
                dateOfBirth = LocalDate.parse(dob);

                if (dateOfBirth.isAfter(LocalDate.now())) {
                    model.addAttribute("account", account);
                    model.addAttribute("error",
                            "Ngày sinh không được ở tương lai.");
                    return "account";
                }
            } catch (DateTimeParseException e) {
                model.addAttribute("account", account);
                model.addAttribute("error", "Ngày sinh không hợp lệ.");
                return "account";
            }
        }

        account.setFullName(fullName.trim());
        account.setDob(dateOfBirth);
        accountRepository.save(account);

        return "redirect:/account?updated";
    }

    // Đổi mật khẩu
    @PostMapping("/account/change-password")
    public String changePassword(
            Authentication authentication,
            @RequestParam String currentPassword,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            Model model) {

        Account account = getCurrentAccount(authentication);

        if (account == null) {
            return "redirect:/login";
        }

        model.addAttribute("account", account);

        if (currentPassword == null || currentPassword.isBlank()
                || newPassword == null || newPassword.isBlank()
                || confirmPassword == null || confirmPassword.isBlank()) {
            model.addAttribute("passwordError",
                    "Vui lòng nhập đầy đủ các trường mật khẩu.");
            return "account";
        }

        if (!passwordEncoder.matches(
                currentPassword, account.getPassword())) {
            model.addAttribute("passwordError",
                    "Mật khẩu hiện tại không chính xác.");
            return "account";
        }

        if (newPassword.length() < 6 || newPassword.length() > 72) {
            model.addAttribute("passwordError",
                    "Mật khẩu mới phải có từ 6 đến 72 ký tự.");
            return "account";
        }

        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("passwordError",
                    "Mật khẩu xác nhận không khớp.");
            return "account";
        }

        if (passwordEncoder.matches(
                newPassword, account.getPassword())) {
            model.addAttribute("passwordError",
                    "Mật khẩu mới phải khác mật khẩu hiện tại.");
            return "account";
        }

        account.setPassword(passwordEncoder.encode(newPassword));
        accountRepository.save(account);

        return "redirect:/account?passwordUpdated";
    }
}
