package com.foodrecovery;

import com.foodrecovery.model.AccountRole;
import com.foodrecovery.model.UserAccount;
import com.foodrecovery.repository.BusinessProfileRepository;
import com.foodrecovery.repository.RecipientProfileRepository;
import com.foodrecovery.repository.UserAccountRepository;
import com.foodrecovery.service.BusinessProfileService;
import com.foodrecovery.service.RecipientProfileService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.*;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class OrganizationProfileTests {
    @Autowired MockMvc mvc;
    @Autowired UserAccountRepository accounts;
    @Autowired BusinessProfileRepository businesses;
    @Autowired RecipientProfileRepository recipients;
    @Autowired BusinessProfileService businessService;
    @Autowired RecipientProfileService recipientService;
    @Autowired EntityManager entityManager;

    private UserAccount account(String email, AccountRole role) {
        return accounts.save(new UserAccount(email, UUID.randomUUID().toString(), role));
    }

    private static MockHttpServletRequestBuilder form(UserAccount owner, String action, String name, String street) {
        boolean business = owner.getRole() == AccountRole.BUSINESS;
        String type = business ? "business" : "recipient";
        var request = post("/" + type + action).with(user(owner.getEmail()).roles(owner.getRole().name()))
                .with(csrf()).param(type + "Name", name)
                .param(type + "Category", business ? "BAKERY" : "FOOD_BANK")
                .param("streetAddress", street).param("city", "Portland").param("state", "ME")
                .param("postalCode", "04101").param("phoneNumber", "+1 (207) 555-0142");
        if (business) return request.param("pickupInstructions", "Side door");
        return request.param("collectionRadiusMiles", "12.75").param("dailyServingDemand", "80")
                .param("storageCapacityServings", "120").param("collectionInstructions", "Before noon");
    }

    private void reload() {
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void simultaneousSubmissionsCreateOnlyOneBusinessProfile() throws Exception {
        // Use committed test data so each request can see the same owner from its own transaction.
        var owner = account(UUID.randomUUID() + "@example.org", AccountRole.BUSINESS);
        var start = new CyclicBarrier(2);
        Callable<Object> submit = () -> {
            start.await(10, TimeUnit.SECONDS);
            return mvc.perform(form(owner, "/onboarding", "Sunrise Bakery", "1 Main St"))
                    .andExpect(redirectedUrl("/business/dashboard"))
                    .andReturn().getFlashMap().get("message");
        };
        try (var workers = Executors.newFixedThreadPool(2)) {
            var first = workers.submit(submit);
            var second = workers.submit(submit);
            assertThat(java.util.List.of(first.get(15, TimeUnit.SECONDS), second.get(15, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder("Your profile has been created.",
                            "You already have a profile. Use Edit profile to make changes.");
            assertThat(businesses.findByUserAccount(owner)).isPresent();
        } finally {
            businesses.findByUserAccount(owner).ifPresent(businesses::delete);
            accounts.delete(owner);
        }
    }

    @Test
    void businessProfileSurvivesReloadAndOnlyAddressChangesClearCoordinates() throws Exception {
        var owner = account("cafe@example.org", AccountRole.BUSINESS);
        mvc.perform(form(owner, "/onboarding", "  Sunrise Bakery  ", "1 Main St"))
                .andExpect(redirectedUrl("/business/dashboard")).andExpect(flash().attributeExists("message"));
        reload();
        var profile = businesses.findByUserAccount(owner).orElseThrow();
        assertThat(profile.getBusinessName()).isEqualTo("Sunrise Bakery");
        assertThat(profile.getCreatedAt()).isNotNull();
        assertThat(profile.getPickupInstructions()).isEqualTo("Side door");
        profile.setLatitude(43.6);
        profile.setLongitude(-70.2);
        mvc.perform(form(owner, "/profile/edit", "Morning Bakery", "1 Main St "))
                .andExpect(redirectedUrl("/business/dashboard")).andExpect(flash().attributeExists("message"));
        reload();
        var edited = businesses.findByUserAccount(owner).orElseThrow();
        assertThat(edited.getLatitude()).isEqualTo(43.6);
        assertThat(edited.getLongitude()).isEqualTo(-70.2);
        assertThat(edited.getBusinessName()).isEqualTo("Morning Bakery");
        mvc.perform(form(owner, "/profile/edit", "Morning Bakery", "2 Main St"))
                .andExpect(redirectedUrl("/business/dashboard"));
        reload();
        var moved = businesses.findByUserAccount(owner).orElseThrow();
        assertThat(moved.getId()).isEqualTo(profile.getId());
        assertThat(moved.getCreatedAt()).isEqualTo(profile.getCreatedAt());
        assertThat(moved.getLatitude()).isNull();
        assertThat(moved.getLongitude()).isNull();
    }

    @Test
    void recipientCanSetAndClearEquipmentAndChangeAddress() throws Exception {
        var owner = account("pantry@example.org", AccountRole.RECIPIENT);
        mvc.perform(form(owner, "/onboarding", "Elm Pantry", "1 Elm St")
                        .param("hasFreezer", "true").param("hasRefrigeration", "true"))
                .andExpect(redirectedUrl("/recipient/dashboard"));
        reload();
        var profile = recipients.findByUserAccount(owner).orElseThrow();
        assertThat(profile.getCollectionRadiusMiles()).isEqualTo(12.75);
        assertThat(profile.getDailyServingDemand()).isEqualTo(80);
        assertThat(profile.getStorageCapacityServings()).isEqualTo(120);
        assertThat(profile.isHasFreezer()).isTrue();
        assertThat(profile.isHasRefrigeration()).isTrue();
        profile.setLatitude(43.6);
        profile.setLongitude(-70.2);
        mvc.perform(form(owner, "/profile/edit", "New Pantry", "1 Elm St"))
                .andExpect(redirectedUrl("/recipient/dashboard"));
        reload();
        var renamed = recipients.findByUserAccount(owner).orElseThrow();
        assertThat(renamed.getLatitude()).isEqualTo(43.6);
        assertThat(renamed.getLongitude()).isEqualTo(-70.2);
        assertThat(renamed.getRecipientName()).isEqualTo("New Pantry");
        mvc.perform(form(owner, "/profile/edit", "Elm Pantry", "2 Elm St")
                        .param("_hasFreezer", "on").param("_hasRefrigeration", "on"))
                .andExpect(redirectedUrl("/recipient/dashboard"));
        reload();
        var edited = recipients.findByUserAccount(owner).orElseThrow();
        assertThat(edited.isHasFreezer()).isFalse();
        assertThat(edited.isHasRefrigeration()).isFalse();
        assertThat(edited.getLatitude()).isNull();
        assertThat(edited.getLongitude()).isNull();
    }

    @ParameterizedTest
    @CsvSource({"BUSINESS,business", "RECIPIENT,recipient"})
    void profileIsScopedToOwnerAndCannotBeReplaced(AccountRole role, String type) throws Exception {
        var one = account("one@example.org", role);
        var two = account("two@example.org", role);
        var asOne = user(one.getEmail()).roles(role.name());
        var asTwo = user(two.getEmail()).roles(role.name());
        String base = "/" + type;
        mvc.perform(form(one, "/onboarding", "First", "1 Main St")
                        .param("approved", "true").param("userAccount.id", two.getId().toString())
                        .param("latitude", "3.25").param("longitude", "-2.75").param("id", "9000"))
                .andExpect(redirectedUrl(base + "/dashboard"));
        reload();
        var id = role == AccountRole.BUSINESS
                ? businesses.findByUserAccount(one).orElseThrow().getId()
                : recipients.findByUserAccount(one).orElseThrow().getId();
        assertThat(id).isNotEqualTo(9000L);
        assertThat(accounts.findById(one.getId()).orElseThrow().isApproved()).isFalse();
        mvc.perform(get(base + "/onboarding").with(asOne)).andExpect(redirectedUrl(base + "/dashboard"));
        mvc.perform(form(one, "/onboarding", "Duplicate", "3 Main St"))
                .andExpect(redirectedUrl(base + "/dashboard"));
        mvc.perform(get(base + "/dashboard").with(asTwo)).andExpect(redirectedUrl(base + "/onboarding"));
        mvc.perform(form(two, "/profile/edit", "Wrong owner", "4 Main St").param("id", id.toString()))
                .andExpect(redirectedUrl(base + "/onboarding"));
        mvc.perform(form(two, "/onboarding", "Second", "2 Main St")).andExpect(redirectedUrl(base + "/dashboard"));
        mvc.perform(form(two, "/profile/edit", "Updated second", "2 Main St")
                        .param("id", id.toString()).param("userAccountId", one.getId().toString())
                        .param("approved", "true"))
                .andExpect(redirectedUrl(base + "/dashboard"));
        reload();
        mvc.perform(get(base + "/dashboard").with(asOne).param("id", id.toString()))
                .andExpect(status().isOk()).andExpect(content().string(containsString("First")))
                .andExpect(content().string(not(containsString("Second"))))
                .andExpect(content().string(not(containsString(one.getPasswordHash()))))
                .andExpect(content().string(not(containsString(one.getEmail()))))
                .andExpect(content().string(containsString("Pending approval")));
        mvc.perform(get(base + "/profile/edit").with(asTwo).param("id", id.toString()))
                .andExpect(status().isOk()).andExpect(content().string(containsString("Updated second")))
                .andExpect(content().string(not(containsString("First"))));
        assertThat(role == AccountRole.BUSINESS ? businesses.count() : recipients.count()).isEqualTo(2);
        assertThat(role == AccountRole.BUSINESS ? businesses.findByUserAccount(one).orElseThrow().getLatitude()
                : recipients.findByUserAccount(one).orElseThrow().getLatitude()).isNull();
        var saved = accounts.findById(two.getId()).orElseThrow();
        assertThat(saved.isApproved()).isFalse();
        saved.setApproved(true);
        reload();
        mvc.perform(get(base + "/dashboard").with(asTwo))
                .andExpect(status().isOk()).andExpect(model().attribute("approved", true));
        for (String url : new String[]{"/index.html", "/api/listings", "/api/klaviyo/test"}) {
            mvc.perform(get(url).with(asOne)).andExpect(status().isForbidden());
            mvc.perform(get(url).with(asTwo)).andExpect(status().isForbidden());
        }
        mvc.perform(post("/api/listings").with(asOne).with(csrf())).andExpect(status().isForbidden());
    }

    @Test
    void invalidBusinessDataDoesNotPersist() throws Exception {
        var owner = account("store@example.org", AccountRole.BUSINESS);
        mvc.perform(post("/business/onboarding").with(user(owner.getEmail()).roles("BUSINESS"))
                        .with(csrf()).param("businessName", " ")
                        .param("phoneNumber", "not a number")
                        .param("pickupInstructions", "x".repeat(256)))
                .andExpect(view().name("profile-form"))
                .andExpect(model().attributeHasFieldErrors("profile", "businessCategory", "businessName",
                        "phoneNumber", "streetAddress", "city", "state", "postalCode", "pickupInstructions"));
        assertThat(businesses.existsByUserAccount(owner)).isFalse();
        mvc.perform(form(owner, "/onboarding", "Initial", "Main St")).andExpect(redirectedUrl("/business/dashboard"));
        mvc.perform(form(owner, "/profile/edit", " ", "Main St")).andExpect(view().name("profile-form"))
                .andExpect(model().attributeHasFieldErrors("profile", "businessName"));
        assertThat(businesses.findByUserAccount(owner).orElseThrow().getBusinessName()).isEqualTo("Initial");
    }

    @ParameterizedTest
    @CsvSource({"0,0,-1", "-5,-5,0", "12501,0,-1", "1.005,0,0"})
    void invalidLogisticsCannotCreateAProfile(String miles, String demand, String capacity) throws Exception {
        var owner = account("shelter@example.org", AccountRole.RECIPIENT);
        mvc.perform(post("/recipient/onboarding").with(user(owner.getEmail()).roles("RECIPIENT")).with(csrf())
                        .param("recipientName", "Local Shelter").param("recipientCategory", "HOMELESS_SHELTER")
                        .param("streetAddress", "Side St").param("city", "Portland").param("state", "ME")
                        .param("phoneNumber", "123").param("postalCode", "---")
                        .param("collectionRadiusMiles", miles).param("dailyServingDemand", demand)
                        .param("storageCapacityServings", capacity))
                .andExpect(view().name("profile-form"))
                .andExpect(model().attributeHasFieldErrors("profile", "collectionRadiusMiles",
                        "dailyServingDemand", "storageCapacityServings", "phoneNumber", "postalCode"));
        assertThat(recipients.existsByUserAccount(owner)).isFalse();
    }

    @Test
    void invalidCategoryAndMalformedNumbersShowConversionErrors() throws Exception {
        var owner = account("shelter@example.org", AccountRole.RECIPIENT);
        mvc.perform(post("/recipient/onboarding").with(user(owner.getEmail()).roles("RECIPIENT")).with(csrf())
                        .param("recipientCategory", "UNKNOWN").param("collectionRadiusMiles", "NaN")
                        .param("dailyServingDemand", "3.5").param("storageCapacityServings", "2147483648"))
                .andExpect(view().name("profile-form"))
                .andExpect(model().attributeHasFieldErrors("profile", "recipientCategory",
                        "collectionRadiusMiles", "dailyServingDemand", "storageCapacityServings"))
                .andExpect(content().string(containsString("Enter a whole number of servings.")));
        assertThat(recipients.existsByUserAccount(owner)).isFalse();
    }

    @ParameterizedTest
    @CsvSource({"BUSINESS,RECIPIENT", "RECIPIENT,BUSINESS"})
    void protectedPathsRequireTheRightRoleAndCsrf(AccountRole expected, AccountRole other) throws Exception {
        var base = "/" + expected.name().toLowerCase(Locale.ROOT);
        for (var page : new String[]{"/dashboard", "/onboarding", "/profile/edit"}) {
            mvc.perform(get(base + page)).andExpect(redirectedUrl("/login"));
            for (var role : new String[]{other.name(), "ADMIN"}) {
                mvc.perform(get(base + page).with(user("other").roles(role))).andExpect(status().isForbidden());
                mvc.perform(post(base + page).with(user("other").roles(role)).with(csrf()))
                        .andExpect(status().isForbidden());
            }
            mvc.perform(post(base + page).with(user("owner").roles(expected.name())))
                    .andExpect(status().isForbidden());
        }
    }

    @Test
    @WithMockUser(username = "owner@example.org", roles = "BUSINESS")
    void serviceAlsoChecksTheSessionAndStoredRole() {
        account("owner@example.org", AccountRole.RECIPIENT);
        assertThatThrownBy(businessService::findCurrent).isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(recipientService::findCurrent).isInstanceOf(AccessDeniedException.class);
    }
}
