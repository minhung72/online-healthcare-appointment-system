package com.example.datlichkhambenh.controllers;

import com.example.datlichkhambenh.entities.Account;
import com.example.datlichkhambenh.repositories.AccountRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final AccountRepository accountRepository;

    public HomeController(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @GetMapping("/")
    public String home(Authentication authentication, Model model) {

        if (authentication != null && authentication.isAuthenticated()
                && !authentication.getName().equals("anonymousUser")) {

            Account account = accountRepository
                    .findByEmail(authentication.getName())
                    .orElse(null);

            if (account != null) {
                model.addAttribute("currentAccount", account);
                model.addAttribute("roleName", account.getRole().getName());
            }
        }

        return "layout";
    }
}