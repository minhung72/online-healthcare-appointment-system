
package com.example.datlichkhambenh.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String showLoginForm(
            @RequestParam(name = "registered", required = false)
            String registered,
            Model model) {

        if (registered != null) {
            model.addAttribute("success",
                    "Đăng ký tài khoản thành công! Hãy đăng nhập.");
        }

        return "login";
    }
}
