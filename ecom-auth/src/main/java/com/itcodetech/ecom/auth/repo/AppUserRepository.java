package com.itcodetech.ecom.auth.repo;

import com.itcodetech.ecom.auth.domain.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface AppUserRepository extends JpaRepository<AppUser, UUID> {
    Optional<AppUser> findByEmail(String email);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update AppUser u set u.tenantId = :tenantId where lower(u.email) = lower(:email)")
    int attachTenant(UUID tenantId, String email);
}
