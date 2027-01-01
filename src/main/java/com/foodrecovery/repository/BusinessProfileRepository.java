package com.foodrecovery.repository;

import com.foodrecovery.model.BusinessProfile;
import com.foodrecovery.model.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BusinessProfileRepository extends JpaRepository<BusinessProfile, Long> {

    Optional<BusinessProfile> findByUserAccount(UserAccount userAccount);

    boolean existsByUserAccount(UserAccount userAccount);
}