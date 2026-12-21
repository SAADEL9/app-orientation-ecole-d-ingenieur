package com.micro.service.recommendationservice.config;

import feign.Request;
import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.concurrent.TimeUnit;

/**
 * Configuration commune aux clients Feign : propagation du jeton Bearer de
 * l'utilisateur courant et délais d'attente courts pour ne pas bloquer le
 * classement.
 */
@Configuration
public class FeignConfig {

    public static final long CONNECT_TIMEOUT_MILLIS = 2_000L;
    public static final long READ_TIMEOUT_MILLIS = 3_000L;

    @Bean
    public Request.Options feignRequestOptions() {
        return new Request.Options(
                CONNECT_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS,
                READ_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS,
                true);
    }

    @Bean
    public RequestInterceptor propagationAuthorizationInterceptor() {
        return template -> {
            String jeton = jetonCourant();
            if (StringUtils.hasText(jeton)) {
                template.header(HttpHeaders.AUTHORIZATION, "Bearer " + jeton);
            }
        };
    }

    /**
     * Lit le jeton auprès du {@link Jwt} du contexte de sécurité. En repli, si
     * l'appel Feign s'exécute sur un autre thread (circuit breaker), relit
     * l'en-tête {@code Authorization} de la requête HTTP d'origine propagée
     * par {@link RequestContextHolder}.
     */
    static String jetonCourant() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null
                && authentication.getPrincipal() instanceof Jwt jwt
                && StringUtils.hasText(jwt.getTokenValue())) {
            return jwt.getTokenValue();
        }
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes instanceof ServletRequestAttributes servletAttributes) {
            String authorization = servletAttributes.getRequest().getHeader(HttpHeaders.AUTHORIZATION);
            if (StringUtils.hasText(authorization)
                    && authorization.regionMatches(true, 0, "Bearer ", 0, 7)) {
                String jeton = authorization.substring(7).trim();
                return StringUtils.hasText(jeton) ? jeton : null;
            }
        }
        return null;
    }
}
