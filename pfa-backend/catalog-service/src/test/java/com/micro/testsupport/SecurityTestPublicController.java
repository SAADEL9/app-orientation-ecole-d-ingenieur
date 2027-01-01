package com.micro.testsupport;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Contrôleur de test : simule une lecture publique du catalogue.
 * Placé hors du package scanné par l'application pour ne pas être chargé par
 * les tests @SpringBootTest.
 */
@RestController
public class SecurityTestPublicController {

    @GetMapping("/catalog/ecoles")
    Map<String, String> lister() {
        return Map.of("statut", "public");
    }
}
