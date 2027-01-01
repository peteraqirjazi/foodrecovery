package com.foodrecovery.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

@Controller
public class PageController {

    @GetMapping("/")
    public String home(Principal principal, Model model) {
        model.addAttribute("signedIn", principal != null);
        return "home";
    }

    @GetMapping({"/login/business", "/login/recipient"})
    public String legacyLogin() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String login(Principal principal) {
        return principal == null ? "login" : "redirect:/account";
    }

    @GetMapping("/account")
    public String account(Principal principal, HttpServletRequest request, Model model) {
        if (request.isUserInRole("BUSINESS")) return "redirect:/business/dashboard";
        if (request.isUserInRole("RECIPIENT")) return "redirect:/recipient/dashboard";
        if (!request.isUserInRole("ADMIN")) throw new AccessDeniedException("Unknown account role");
        model.addAttribute("email", principal.getName());
        model.addAttribute("role", "ADMIN");
        return "account";
    }
}
