package com.foodrecovery.service;

import com.foodrecovery.model.AccountRole;
import com.foodrecovery.model.UserAccount;
import com.foodrecovery.repository.UserAccountRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
class ProfileAccounts {

    private final UserAccountRepository accounts;

    ProfileAccounts(UserAccountRepository accounts) {
        this.accounts = accounts;
    }

    UserAccount current(AccountRole role) {
        return require(role, false);
    }

    // Serialize creation on the owning row, including when the profile doesn't exist yet.
    UserAccount lockForCreation(AccountRole role) {
        return require(role, true);
    }

    private UserAccount require(AccountRole role, boolean lock) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()
                || !auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_" + role.name()))) {
            throw new AccessDeniedException("Organization account required");
        }
        var account = lock ? accounts.findForProfileCreation(auth.getName())
                           : accounts.findByEmail(auth.getName());
        return account.filter(UserAccount::isEnabled)
                .filter(user -> user.getRole() == role)
                .orElseThrow(() -> new AccessDeniedException("Organization account required"));
    }
}
