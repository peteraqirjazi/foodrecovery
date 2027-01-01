package com.foodrecovery.service;

import com.foodrecovery.dto.BusinessProfileRequest;
import com.foodrecovery.dto.ProfileView;
import com.foodrecovery.model.AccountRole;
import com.foodrecovery.model.BusinessProfile;
import com.foodrecovery.repository.BusinessProfileRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.Optional;

@Service
@Validated
@Transactional(readOnly = true)
public class BusinessProfileService {

    private final ProfileAccounts accounts;
    private final BusinessProfileRepository profiles;

    public BusinessProfileService(ProfileAccounts accounts, BusinessProfileRepository profiles) {
        this.accounts = accounts;
        this.profiles = profiles;
    }

    public Optional<ProfileView<BusinessProfileRequest>> findCurrent() {
        var owner = accounts.current(AccountRole.BUSINESS);
        return profiles.findByUserAccount(owner)
                .map(profile -> new ProfileView<>(details(profile), owner.isApproved()));
    }

    @Transactional
    public boolean create(@Valid BusinessProfileRequest request) {
        var owner = accounts.lockForCreation(AccountRole.BUSINESS);
        if (profiles.existsByUserAccount(owner)) {
            return false;
        }
        var profile = new BusinessProfile(owner);
        apply(profile, request);
        profiles.save(profile);
        return true;
    }

    @Transactional
    public boolean update(@Valid BusinessProfileRequest request) {
        var owner = accounts.current(AccountRole.BUSINESS);
        var existing = profiles.findByUserAccount(owner);
        existing.ifPresent(profile -> apply(profile, request));
        return existing.isPresent();
    }

    private static void apply(BusinessProfile profile, BusinessProfileRequest request) {
        String street = request.streetAddress().strip();
        String city = request.city().strip();
        String state = request.state().strip();
        String postalCode = request.postalCode().strip();
        if (!street.equals(profile.getStreetAddress()) || !city.equals(profile.getCity())
                || !state.equals(profile.getState()) || !postalCode.equals(profile.getPostalCode())) {
            profile.setLatitude(null);
            profile.setLongitude(null);
        }

        profile.setBusinessName(request.businessName().strip());
        profile.setBusinessCategory(request.businessCategory());
        profile.setStreetAddress(street);
        profile.setCity(city);
        profile.setState(state);
        profile.setPostalCode(postalCode);
        profile.setPhoneNumber(request.phoneNumber().strip());
        profile.setPickupInstructions(request.pickupInstructions());
    }

    private static BusinessProfileRequest details(BusinessProfile profile) {
        return new BusinessProfileRequest(
                profile.getBusinessName(), profile.getBusinessCategory(),
                profile.getStreetAddress(), profile.getCity(), profile.getState(),
                profile.getPostalCode(), profile.getPhoneNumber(),
                profile.getPickupInstructions());
    }
}
