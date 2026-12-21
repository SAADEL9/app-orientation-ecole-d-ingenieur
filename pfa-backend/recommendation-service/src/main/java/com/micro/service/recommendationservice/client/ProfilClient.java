package com.micro.service.recommendationservice.client;

import com.micro.service.recommendationservice.client.dto.ProfilDto;
import com.micro.service.recommendationservice.client.dto.ResumeAcademiqueDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Optional;

/**
 * Accès en lecture au profil et au résumé académique de l'utilisateur porteur
 * du jeton. Une indisponibilité du service profil ne lève jamais d'exception :
 * le repli retourne {@link Optional#empty()} pour laisser le moteur utiliser
 * la moyenne déclarée dans le questionnaire.
 */
@FeignClient(name = "profile-service", contextId = "profilClient",
        fallbackFactory = ProfilClientFallbackFactory.class)
public interface ProfilClient {

    @GetMapping("/profile")
    Optional<ProfilDto> obtenirProfil();

    @GetMapping("/profile/releves/resume")
    Optional<ResumeAcademiqueDto> obtenirResumeAcademique();
}
