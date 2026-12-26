package com.micro.service.recommendationservice.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SecurityConfigTest {

    @Test
    void convertitLeClaimRolesEnAutoritesRole() {
        Jwt jwt = Jwt.withTokenValue("jeton")
                .header("alg", "RS256")
                .subject("11111111-1111-1111-1111-111111111111")
                .claim("roles", List.of("ADMIN", "STUDENT"))
                .build();

        var authentication = SecurityConfig.jwtAuthenticationConverter().convert(jwt);

        assertThat(authentication).isNotNull();
        assertThat(authentication.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .contains("ROLE_ADMIN", "ROLE_STUDENT");
    }

    @Test
    void sansClaimRoles_aucuneAutorite() {
        Jwt jwt = Jwt.withTokenValue("jeton")
                .header("alg", "RS256")
                .subject("11111111-1111-1111-1111-111111111111")
                .build();

        JwtAuthenticationConverter converter = SecurityConfig.jwtAuthenticationConverter();
        var authentication = converter.convert(jwt);

        assertThat(authentication).isNotNull();
        assertThat(authentication.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .doesNotContain("ROLE_ADMIN", "ROLE_STUDENT")
                .containsOnly("FACTOR_BEARER");
    }
}
