package com.saad.authservice.repository;

import com.saad.authservice.entities.Role;
import com.saad.authservice.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID>, JpaSpecificationExecutor<User> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);

    long countByRole(Role role);
    long countByActif(boolean actif);
    long countByRoleAndActifTrue(Role role);
    long countByCreatedAtAfter(Instant seuil);
}
