package com.foodrecovery.service;

import com.foodrecovery.dto.RecipientProfileRequest;
import com.foodrecovery.dto.ProfileView;
import com.foodrecovery.model.AccountRole;
import com.foodrecovery.model.RecipientProfile;
import com.foodrecovery.repository.RecipientProfileRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@Validated
@Transactional(readOnly = true)
public class RecipientProfileService {

    private final ProfileAccounts accounts;
    private final RecipientProfileRepository profiles;

    public RecipientProfileService(ProfileAccounts accounts, RecipientProfileRepository profiles) {
        this.accounts = accounts;
        this.profiles = profiles;
    }

    public Optional<ProfileView<RecipientProfileRequest>> findCurrent() {
        var owner = accounts.current(AccountRole.RECIPIENT);
        return profiles.findByUserAccount(owner)
                .map(profile -> new ProfileView<>(details(profile), owner.isApproved()));
    }

    @Transactional
    public boolean create(@Valid RecipientProfileRequest request) {
        var owner = accounts.lockForCreation(AccountRole.RECIPIENT);
        if (profiles.existsByUserAccount(owner)) {
            return false;
        }
        var profile = new RecipientProfile(owner);
        apply(profile, request);
        profiles.save(profile);
        return true;
    }

    @Transactional
    public boolean update(@Valid RecipientProfileRequest request) {
        var owner = accounts.current(AccountRole.RECIPIENT);
        var existing = profiles.findByUserAccount(owner);
        existing.ifPresent(profile -> apply(profile, request));
        return existing.isPresent();
    }

    private static void apply(RecipientProfile profile, RecipientProfileRequest request) {
        String street = request.streetAddress().strip();
        String city = request.city().strip();
        String state = request.state().strip();
        String postalCode = request.postalCode().strip();
        if (!street.equals(profile.getStreetAddress()) || !city.equals(profile.getCity())
                || !state.equals(profile.getState()) || !postalCode.equals(profile.getPostalCode())) {
            profile.setLatitude(null);
            profile.setLongitude(null);
        }

        profile.setRecipientName(request.recipientName().strip());
        profile.setRecipientCategory(request.recipientCategory());
        profile.setStreetAddress(street);
        profile.setCity(city);
        profile.setState(state);
        profile.setPostalCode(postalCode);
        profile.setPhoneNumber(request.phoneNumber().strip());
        profile.setCollectionRadiusMiles(request.collectionRadiusMiles().doubleValue());
        profile.setDailyServingDemand(request.dailyServingDemand());
        profile.setStorageCapacityServings(request.storageCapacityServings());
        profile.setHasRefrigeration(request.hasRefrigeration());
        profile.setHasFreezer(request.hasFreezer());
        profile.setCollectionInstructions(request.collectionInstructions());
    }

    private static RecipientProfileRequest details(RecipientProfile profile) {
        return new RecipientProfileRequest(
                profile.getRecipientName(), profile.getRecipientCategory(),
                profile.getStreetAddress(), profile.getCity(), profile.getState(),
                profile.getPostalCode(), profile.getPhoneNumber(),
                BigDecimal.valueOf(profile.getCollectionRadiusMiles()),
                profile.getDailyServingDemand(), profile.getStorageCapacityServings(),
                profile.isHasRefrigeration(), profile.isHasFreezer(),
                profile.getCollectionInstructions());
    }
}
