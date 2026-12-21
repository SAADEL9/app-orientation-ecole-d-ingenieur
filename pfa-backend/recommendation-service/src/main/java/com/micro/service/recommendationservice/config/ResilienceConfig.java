package com.micro.service.recommendationservice.config;

import com.micro.service.recommendationservice.client.CatalogueClientFallbackFactory;
import com.micro.service.recommendationservice.client.ProfilClientFallbackFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Déclare les fabriques de repli utilisées par les clients Feign lorsque le
 * circuit breaker s'ouvre ou qu'un appel échoue.
 */
@Configuration
public class ResilienceConfig {

    @Bean
    public ProfilClientFallbackFactory profilClientFallbackFactory() {
        return new ProfilClientFallbackFactory();
    }

    @Bean
    public CatalogueClientFallbackFactory catalogueClientFallbackFactory() {
        return new CatalogueClientFallbackFactory();
    }
}
