package com.foodrecovery.controller;

import com.foodrecovery.dto.RecipientProfileRequest;
import com.foodrecovery.dto.ProfileView;
import com.foodrecovery.model.RecipientCategory;
import com.foodrecovery.service.RecipientProfileService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/recipient")
public class RecipientProfileController extends ProfilePages<RecipientProfileRequest> {
    private final RecipientProfileService profiles;

    public RecipientProfileController(RecipientProfileService profiles) {
        super("/recipient", RecipientCategory.values());
        this.profiles = profiles;
    }

    @Override
    Optional<ProfileView<RecipientProfileRequest>> current() {
        return profiles.findCurrent();
    }

    @Override
    RecipientProfileRequest blank() {
        return new RecipientProfileRequest(null, null, null, null, null, null, null,
                null, null, null, false, false, null);
    }

    @PostMapping("/onboarding")
    public String create(@Valid @ModelAttribute("profile") RecipientProfileRequest request,
                         BindingResult errors, Model model, RedirectAttributes flash) {
        if (errors.hasErrors()) return form(model, false);
        return created(profiles.create(request), flash);
    }

    @PostMapping("/profile/edit")
    public String update(@Valid @ModelAttribute("profile") RecipientProfileRequest request,
                         BindingResult errors, Model model, RedirectAttributes flash) {
        if (errors.hasErrors()) return form(model, true);
        return updated(profiles.update(request), flash);
    }
}
