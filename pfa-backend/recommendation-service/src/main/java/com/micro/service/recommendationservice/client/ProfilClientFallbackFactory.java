package com.micro.service.recommendationservice.client;

import com.micro.service.recommendationservice.client.dto.ProfilDto;
import com.micro.service.recommendationservice.client.dto.ResumeAcademiqueDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;

import java.util.Optional;

/**
 * Repli de {@link ProfilClient} : le profil est facultatif, une panne du
 * service profil dégrade le score sans faire échouer la requête.
 */
@Slf4j
public class ProfilClientFallbackFactory implements FallbackFactory<ProfilClient> {

    @Override
    public ProfilClient create(Throwable cause) {
        log.warn("profile-service indisponible ou en erreur ({}). Repli sur la moyenne déclarée du questionnaire.",
                cause == null ? "cause inconnue" : cause.toString());
        return new ProfilClient() {
            @Override
            public Optional<ProfilDto> obtenirProfil() {
                return Optional.empty();
            }

            @Override
            public Optional<ResumeAcademiqueDto> obtenirResumeAcademique() {
                return Optional.empty();
            }
        };
    }
}
