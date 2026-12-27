package com.micro.testsupport;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Contrôleur de test : simule une écriture d'administration du catalogue.
 * Placé hors du package scanné par l'application pour ne pas être chargé par
 * les tests @SpringBootTest.
 */
@RestController
public class SecurityTestAdminController {

    @PostMapping("/catalog/admin/ecoles")
    @PreAuthorize("hasRole('ADMIN')")
    Map<String, String> creer() {
        return Map.of("statut", "admin");
    }
}
