package com.micro.service.recommendationservice.client;

import com.micro.service.recommendationservice.exception.CatalogueIndisponibleException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(OutputCaptureExtension.class)
class CatalogueClientFallbackFactoryTest {

    @Test
    void repli_leveCatalogueIndisponibleEtJournaliseUnAvertissement(CapturedOutput output) {
        IOException cause = new IOException("connexion refusée");
        CatalogueClient repli = new CatalogueClientFallbackFactory().create(cause);

        assertThatThrownBy(repli::filieresReference)
                .isInstanceOf(CatalogueIndisponibleException.class)
                .hasMessage(CatalogueIndisponibleException.MESSAGE_PAR_DEFAUT)
                .hasCause(cause);
        assertThat(output.getAll())
                .contains("WARN")
                .contains("catalog-service indisponible");
    }
}
