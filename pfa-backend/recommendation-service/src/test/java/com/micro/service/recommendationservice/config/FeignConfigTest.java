package com.micro.service.recommendationservice.config;

import feign.Request;
import feign.RequestTemplate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class FeignConfigTest {

    private final FeignConfig config = new FeignConfig();

    @AfterEach
    void nettoyerContexte() {
        SecurityContextHolder.clearContext();
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void options_connectTimeout2sEtReadTimeout3s() {
        Request.Options options = config.feignRequestOptions();

        assertThat(options.connectTimeoutMillis()).isEqualTo(2_000);
        assertThat(options.readTimeoutMillis()).isEqualTo(3_000);
    }

    @Test
    void interception_avecJwtCourant_ajouteLeHeaderBearer() {
        SecurityContextHolder.getContext().setAuthentication(
                new JwtAuthenticationToken(jeton("jeton-etudiant")));
        RequestTemplate template = new RequestTemplate();

        config.propagationAuthorizationInterceptor().apply(template);

        assertThat(headerAuthorization(template)).isEqualTo("Bearer jeton-etudiant");
    }

    @Test
    void interception_sansAuthentification_nAjouteAucunHeader() {
        RequestTemplate template = new RequestTemplate();

        config.propagationAuthorizationInterceptor().apply(template);

        assertThat(headerAuthorization(template)).isNull();
    }

    @Test
    void interception_surThreadSecondaire_sansSecurityContext_relitLaRequeteOrigine() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer jeton-http");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        RequestTemplate template = new RequestTemplate();

        config.propagationAuthorizationInterceptor().apply(template);

        assertThat(headerAuthorization(template)).isEqualTo("Bearer jeton-http");
    }

    @Test
    void interception_headerNonBearer_ignore() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(HttpHeaders.AUTHORIZATION, "Basic dXNlcjpwYXNz");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        RequestTemplate template = new RequestTemplate();

        config.propagationAuthorizationInterceptor().apply(template);

        assertThat(headerAuthorization(template)).isNull();
    }

    private static String headerAuthorization(RequestTemplate template) {
        for (var entree : template.headers().entrySet()) {
            if (HttpHeaders.AUTHORIZATION.equalsIgnoreCase(entree.getKey())) {
                return entree.getValue().isEmpty() ? null : entree.getValue().iterator().next();
            }
        }
        return null;
    }

    private static Jwt jeton(String token) {
        return Jwt.withTokenValue(token)
                .header("alg", "RS256")
                .subject("11111111-1111-1111-1111-111111111111")
                .issuedAt(Instant.parse("2026-12-19T09:00:00Z"))
                .expiresAt(Instant.parse("2026-12-19T11:00:00Z"))
                .build();
    }
}
