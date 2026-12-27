package com.micro.service.catalogservice.config;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Contrôleur de test : simule une lecture publique du catalogue. */
@RestController
public class SecurityTestPublicController {

    @GetMapping("/catalog/ecoles")
    Map<String, String> lister() {
        return Map.of("statut", "public");
    }
}
