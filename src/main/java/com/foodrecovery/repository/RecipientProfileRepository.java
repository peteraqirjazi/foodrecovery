package com.foodrecovery.repository;

import com.foodrecovery.model.RecipientProfile;
import com.foodrecovery.model.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RecipientProfileRepository extends JpaRepository<RecipientProfile, Long> {

    Optional<RecipientProfile> findByUserAccount(UserAccount userAccount);

    boolean existsByUserAccount(UserAccount userAccount);
}