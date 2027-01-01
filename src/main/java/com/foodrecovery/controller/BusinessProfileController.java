package com.foodrecovery.controller;

import com.foodrecovery.dto.BusinessProfileRequest;
import com.foodrecovery.dto.ProfileView;
import com.foodrecovery.model.BusinessCategory;
import com.foodrecovery.service.BusinessProfileService;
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
@RequestMapping("/business")
public class BusinessProfileController extends ProfilePages<BusinessProfileRequest> {
    private final BusinessProfileService profiles;

    public BusinessProfileController(BusinessProfileService profiles) {
        super("/business", BusinessCategory.values());
        this.profiles = profiles;
    }

    @Override
    Optional<ProfileView<BusinessProfileRequest>> current() {
        return profiles.findCurrent();
    }

    @Override
    BusinessProfileRequest blank() {
        return new BusinessProfileRequest(null, null, null, null, null, null, null, null);
    }

    @PostMapping("/onboarding")
    public String create(@Valid @ModelAttribute("profile") BusinessProfileRequest request,
                         BindingResult errors, Model model, RedirectAttributes flash) {
        if (errors.hasErrors()) return form(model, false);
        return created(profiles.create(request), flash);
    }

    @PostMapping("/profile/edit")
    public String update(@Valid @ModelAttribute("profile") BusinessProfileRequest request,
                         BindingResult errors, Model model, RedirectAttributes flash) {
        if (errors.hasErrors()) return form(model, true);
        return updated(profiles.update(request), flash);
    }
}
