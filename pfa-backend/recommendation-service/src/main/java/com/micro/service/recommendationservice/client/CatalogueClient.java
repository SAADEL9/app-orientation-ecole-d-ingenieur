package com.micro.service.recommendationservice.client;

import com.micro.service.recommendationservice.client.dto.FiliereReferenceDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * Accès en lecture au référentiel du catalogue. Le jeton de l'utilisateur
 * courant est propagé par {@code FeignConfig} ; aucun identifiant n'est
 * transmis dans l'URL.
 */
@FeignClient(name = "catalog-service", contextId = "catalogueClient",
        fallbackFactory = CatalogueClientFallbackFactory.class)
public interface CatalogueClient {

    /** Référentiel complet, trié par identifiant, non paginé. */
    @GetMapping("/catalog/filieres/reference")
    List<FiliereReferenceDto> filieresReference();
}
