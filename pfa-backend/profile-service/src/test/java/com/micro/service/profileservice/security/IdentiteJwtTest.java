package com.micro.service.profileservice.security;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class IdentiteJwtTest {

    @Test
    void litLIdentifiantDepuisLeSujetDuJeton() {
        UUID utilisateurId = UUID.randomUUID();
        Jwt jwt = jwtAvecSujet(utilisateurId.toString());

        assertThat(IdentiteJwt.utilisateurId(jwt)).isEqualTo(utilisateurId);
    }

    @Test
    void refuseUnSujetQuiNEstPasUnUuid() {
        Jwt jwt = jwtAvecSujet("pas-un-uuid");

        assertThatThrownBy(() -> IdentiteJwt.utilisateurId(jwt))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(exception -> assertThat(((ResponseStatusException) exception).getStatusCode())
                        .isEqualTo(HttpStatus.UNAUTHORIZED));
    }

    private Jwt jwtAvecSujet(String sujet) {
        return Jwt.withTokenValue("jeton")
                .header("alg", "none")
                .subject(sujet)
                .build();
    }
}
