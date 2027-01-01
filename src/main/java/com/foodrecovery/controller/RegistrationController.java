package com.foodrecovery.controller;

import com.foodrecovery.model.AccountRole;
import com.foodrecovery.model.UserAccount;
import com.foodrecovery.repository.UserAccountRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Controller
public class RegistrationController {

    private final UserAccountRepository repository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationController(
            UserAccountRepository repository,
            PasswordEncoder passwordEncoder) {

        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/register")
    public String registrationPage() {
        return "register";
    }

    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute RegistrationRequest request,
            BindingResult errors,
            Model model) {

        model.addAttribute("selectedRole", request.role());
        if (errors.hasFieldErrors("role")) {
            model.addAttribute("error", "Choose Business or Recipient to continue.");
            return "register";
        }
        if (errors.hasFieldErrors("confirmPassword")) {
            model.addAttribute("error", "Re-enter your password to confirm it.");
            return "register";
        }
        if (errors.hasErrors()) {
            model.addAttribute("error", "Invalid registration details.");
            return "register";
        }

        if (!request.password().equals(request.confirmPassword())) {
            model.addAttribute("error", "Passwords do not match. Please try again.");
            return "register";
        }

        if (request.role() != AccountRole.BUSINESS
                && request.role() != AccountRole.RECIPIENT) {

            model.addAttribute("error", "Invalid account type.");
            return "register";
        }

        if (request.password().getBytes(StandardCharsets.UTF_8)
                .length > 72) {

            model.addAttribute("error", "Password is too long.");
            return "register";
        }

        String email = request.email()
                .strip()
                .toLowerCase(Locale.ROOT);

        if (repository.existsByEmail(email)) {
            model.addAttribute("error", "Unable to register this account.");
            return "register";
        }

        UserAccount account = new UserAccount(
                email,
                passwordEncoder.encode(request.password()),
                request.role()
        );

        try {
            repository.save(account);
        } catch (DataIntegrityViolationException e) {
            model.addAttribute("error", "Unable to register this account.");
            return "register";
        }

        return "redirect:/login?registered";
    }

    public record RegistrationRequest(
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(min = 12, max = 72) String password,
            @NotBlank String confirmPassword,
            @NotNull AccountRole role
    ) {}
}
