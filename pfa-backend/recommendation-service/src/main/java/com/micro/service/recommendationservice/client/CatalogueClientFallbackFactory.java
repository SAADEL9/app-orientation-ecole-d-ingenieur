package com.micro.service.recommendationservice.client;

import com.micro.service.recommendationservice.exception.CatalogueIndisponibleException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;

/**
 * Repli de {@link CatalogueClient} : sans référentiel, aucun classement n'est
 * possible. L'échec est converti en exception métier puis exposé en 503 par le
 * gestionnaire d'exceptions.
 */
@Slf4j
public class CatalogueClientFallbackFactory implements FallbackFactory<CatalogueClient> {

    @Override
    public CatalogueClient create(Throwable cause) {
        log.warn("catalog-service indisponible ou en erreur ({}).",
                cause == null ? "cause inconnue" : cause.toString());
        return () -> {
            throw new CatalogueIndisponibleException(cause);
        };
    }
}
