package com.saad.authservice.dto;

import com.saad.authservice.entities.User;

/** Unique voie de conversion d'une entité User vers son DTO public (sans passwordHash). */
public final class UserMapper {

    private UserMapper() {
    }

    public static UserDto versDto(User u) {
        return new UserDto(
                u.getId() == null ? null : u.getId().toString(),
                u.getEmail(),
                u.getName(),
                u.getRole() == null ? null : u.getRole().name(),
                u.isActif(),
                u.getProvider() == null ? null : u.getProvider().name(),
                u.getCreatedAt()
        );
    }
}
