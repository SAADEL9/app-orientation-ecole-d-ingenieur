package com.micro.service.catalogservice.support;

import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Base des tests d'intégration PostgreSQL.
 *
 * <p>Un seul conteneur est démarré pour toute la JVM de test (pattern
 * « singleton container ») et partagé par toutes les classes. Si Docker n'est
 * pas joignable (par exemple IntelliJ sous Windows alors que Docker tourne
 * uniquement dans WSL), les tests sont ignorés avec un message explicite au
 * lieu d'échouer sur une erreur d'initialisation.</p>
 */
@ExtendWith(DockerDisponibleCondition.class)
public abstract class AbstractPostgresTest {

    private static PostgreSQLContainer postgres;

    @DynamicPropertySource
    static void datasourceProperties(DynamicPropertyRegistry registry) {
        PostgreSQLContainer conteneur = postgres();
        registry.add("spring.datasource.url", conteneur::getJdbcUrl);
        registry.add("spring.datasource.username", conteneur::getUsername);
        registry.add("spring.datasource.password", conteneur::getPassword);
    }

    private static synchronized PostgreSQLContainer postgres() {
        if (postgres == null) {
            postgres = new PostgreSQLContainer("postgres:16");
            postgres.start();
        }
        return postgres;
    }
}
