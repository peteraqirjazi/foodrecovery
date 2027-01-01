package com.foodrecovery.controller;

import com.foodrecovery.model.AccountRole;
import jakarta.servlet.http.HttpServletRequest;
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
        model.addAttribute("email", principal.getName());
        for (AccountRole role : AccountRole.values()) {
            if (request.isUserInRole(role.name())) {
                model.addAttribute("role", role.name());
                break;
            }
        }
        return "account";
    }
}
