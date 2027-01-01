package com.foodrecovery.controller;

import com.foodrecovery.dto.ProfileView;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

abstract class ProfilePages<T> {
    private final String base;
    private final Enum<?>[] categories;

    ProfilePages(String base, Enum<?>[] categories) {
        this.base = base;
        this.categories = categories;
    }

    abstract Optional<ProfileView<T>> current();
    abstract T blank();

    @InitBinder("profile")
    public void bindRequest(WebDataBinder binder) {
        binder.setDeclarativeBinding(true);
    }

    @ModelAttribute
    public void pageContext(Model model) {
        model.addAttribute("base", base);
        model.addAttribute("business", base.equals("/business"));
        model.addAttribute("categories", categories);
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        var view = current();
        if (view.isEmpty()) return "redirect:" + base + "/onboarding";
        model.addAttribute("profile", view.get().details());
        model.addAttribute("approved", view.get().approved());
        return "dashboard";
    }

    @GetMapping("/onboarding")
    public String onboarding(Model model) {
        if (current().isPresent()) return "redirect:" + base + "/dashboard";
        model.addAttribute("profile", blank());
        return form(model, false);
    }

    @GetMapping("/profile/edit")
    public String edit(Model model) {
        var view = current();
        if (view.isEmpty()) return "redirect:" + base + "/onboarding";
        model.addAttribute("profile", view.get().details());
        return form(model, true);
    }

    String form(Model model, boolean editing) {
        model.addAttribute("editing", editing);
        model.addAttribute("action", base + (editing ? "/profile/edit" : "/onboarding"));
        return "profile-form";
    }

    String created(boolean created, RedirectAttributes flash) {
        flash.addFlashAttribute("message", created
                ? "Your profile has been created."
                : "You already have a profile. Use Edit profile to make changes.");
        return "redirect:" + base + "/dashboard";
    }

    String updated(boolean updated, RedirectAttributes flash) {
        if (!updated) return "redirect:" + base + "/onboarding";
        flash.addFlashAttribute("message", "Your profile has been updated.");
        return "redirect:" + base + "/dashboard";
    }
}
