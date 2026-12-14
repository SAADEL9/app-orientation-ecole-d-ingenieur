package com.micro.service.profileservice.security;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

/** The user identity always comes from the JWT subject, never from the request. */
public final class IdentiteJwt {

    private IdentiteJwt() {
    }

    public static UUID utilisateurId(Jwt jwt) {
        try {
            return UUID.fromString(jwt.getSubject());
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Jeton sans identifiant utilisateur valide");
        }
    }
}
