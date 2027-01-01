package com.foodrecovery;

import com.foodrecovery.model.AccountRole;
import com.foodrecovery.model.UserAccount;
import com.foodrecovery.repository.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PublicPagesTests {

    @Autowired MockMvc mvc;
    @Autowired UserAccountRepository accounts;
    @Autowired PasswordEncoder encoder;

    private final String password = UUID.randomUUID().toString();

    @Test
    void visitorsCanReachTheHomepageAndSignInButNotThePrototypeOrAccount() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/login\"")))
                .andExpect(content().string(not(containsString("href=\"/login/"))));
        mvc.perform(get("/public/site.css")).andExpect(status().isOk());
        mvc.perform(get("/login")).andExpect(status().isOk())
                .andExpect(content().string(not(containsString("name=\"confirmPassword\""))))
                .andExpect(content().string(not(containsString("name=\"portal\""))))
                .andExpect(content().string(not(containsString("name=\"role\""))))
                .andExpect(content().string(containsString("name=\"_csrf\"")));
        for (String path : new String[]{"/account", "/index.html", "/api/listings",
                "/login/business", "/login/recipient"}) {
            mvc.perform(get(path)).andExpect(redirectedUrl("/login"));
        }
    }

    @Test
    void registrationRequiresAnExplicitAccountType() throws Exception {
        for (String path : new String[]{"/register", "/register?role=BUSINESS", "/register?role=RECIPIENT"}) {
            mvc.perform(get(path))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("name=\"confirmPassword\"")))
                    .andExpect(content().string(containsString("value=\"BUSINESS\"")))
                    .andExpect(content().string(containsString("value=\"RECIPIENT\"")))
                    .andExpect(content().string(not(containsString("checked"))));
        }
        String email = "undecided@example.org";
        mvc.perform(post("/register").with(csrf()).param("email", email).param("password", password)
                        .param("confirmPassword", password))
                .andExpect(view().name("register"))
                .andExpect(model().attributeHasFieldErrors("registrationRequest", "role"))
                .andExpect(content().string(not(containsString("checked"))));
        assertThat(accounts.existsByEmail(email)).isFalse();
    }

    @Test
    void registrationRequiresMatchingPasswords() throws Exception {
        String email = "bakery@example.org";
        mvc.perform(post("/register").with(csrf()).param("role", "BUSINESS")
                        .param("email", email).param("password", password))
                .andExpect(view().name("register"))
                .andExpect(model().attributeHasFieldErrors("registrationRequest", "confirmPassword"));
        assertThat(accounts.existsByEmail(email)).isFalse();

        mvc.perform(post("/register").with(csrf()).param("role", "BUSINESS")
                        .param("email", email).param("password", password)
                        .param("confirmPassword", password + " "))
                .andExpect(view().name("register"))
                .andExpect(content().string(containsString("Passwords do not match")))
                .andExpect(content().string(not(containsString(password))));
        assertThat(accounts.existsByEmail(email)).isFalse();
    }

    @ParameterizedTest
    @CsvSource({"BUSINESS,Business", "RECIPIENT,Recipient"})
    void sharedSignInUsesTheRegisteredRole(AccountRole role, String label) throws Exception {
        String email = "member@example.org";
        mvc.perform(post("/register").with(csrf())
                        .param("email", email).param("password", "short").param("confirmPassword", "short")
                        .param("role", role.name()))
                .andExpect(view().name("register"))
                .andExpect(model().attribute("selectedRole", role))
                .andExpect(content().string(containsString("checked=\"checked\"")));
        mvc.perform(post("/register").with(csrf())
                        .param("email", email).param("password", password).param("confirmPassword", password)
                        .param("role", role.name()))
                .andExpect(redirectedUrl("/login?registered"));
        var account = accounts.findByEmail(email).orElseThrow();
        assertThat(account.getRole()).isEqualTo(role);
        assertThat(encoder.matches(password, account.getPasswordHash())).isTrue();

        mvc.perform(post("/login").with(csrf())
                        .param("username", email).param("password", "incorrect"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));

        var result = mvc.perform(post("/login").with(csrf())
                        .param("username", "member@EXAMPLE.ORG").param("password", password))
                .andExpect(authenticated().withUsername(email).withRoles(role.name()))
                .andExpect(redirectedUrl("/account"))
                .andReturn();
        var session = (MockHttpSession) result.getRequest().getSession(false);
        String base = "/" + label.toLowerCase(java.util.Locale.ROOT);
        mvc.perform(get("/account").session(session)).andExpect(redirectedUrl(base + "/dashboard"));
        mvc.perform(get(base + "/dashboard").session(session)).andExpect(redirectedUrl(base + "/onboarding"));
        mvc.perform(get(base + "/onboarding").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(label)))
                .andExpect(content().string(not(containsString(email))));
        mvc.perform(get("/api/listings").session(session)).andExpect(status().isForbidden());
        mvc.perform(get("/api/klaviyo/test").session(session)).andExpect(status().isForbidden());
        mvc.perform(post("/logout").session(session).with(csrf()))
                .andExpect(redirectedUrl("/login?logout"))
                .andExpect(unauthenticated());
    }

    @Test
    void signInIgnoresSubmittedRoles() throws Exception {
        String email = "bakery@example.org";
        accounts.save(new UserAccount(email, encoder.encode(password), AccountRole.BUSINESS));
        mvc.perform(post("/login").with(csrf()).param("role", "ADMIN").param("portal", "recipient")
                        .param("username", email).param("password", password))
                .andExpect(authenticated().withRoles("BUSINESS"))
                .andExpect(redirectedUrl("/account"));
    }

    @Test
    void sharedSignInPreservesExistingAdminAccessWithoutAllowingAdminRegistration() throws Exception {
        String email = "admin@example.org";
        mvc.perform(post("/register").with(csrf()).param("email", email)
                        .param("password", password).param("confirmPassword", password).param("role", "ADMIN"))
                .andExpect(model().attributeExists("error"));
        assertThat(accounts.existsByEmail(email)).isFalse();
        accounts.save(new UserAccount(email, encoder.encode(password), AccountRole.ADMIN));
        mvc.perform(post("/login").with(csrf()).param("username", email).param("password", password))
                .andExpect(authenticated().withRoles("ADMIN"))
                .andExpect(redirectedUrl("/account"));
    }

    @Test
    void formsRequireCsrfTokens() throws Exception {
        for (String path : new String[]{"/register", "/login", "/logout"}) {
            mvc.perform(post(path)).andExpect(status().isForbidden());
        }
    }
}
