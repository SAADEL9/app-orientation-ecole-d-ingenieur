package com.micro.service.recommendationservice.client;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(OutputCaptureExtension.class)
class ProfilClientFallbackFactoryTest {

    @Test
    void repli_retourneDesOptionsVidesEtJournaliseUnAvertissement(CapturedOutput output) {
        ProfilClient repli = new ProfilClientFallbackFactory()
                .create(new IOException("connexion refusée"));

        assertThat(repli.obtenirProfil()).isEmpty();
        assertThat(repli.obtenirResumeAcademique()).isEmpty();
        assertThat(output.getAll())
                .contains("WARN")
                .contains("profile-service indisponible")
                .contains("Repli sur la moyenne déclarée");
    }
}
