package com.micro.service.recommendationservice.exception;

/**
 * Le référentiel du catalogue n'a pas pu être obtenu (service indisponible,
 * circuit ouvert ou réponse en erreur).
 */
public class CatalogueIndisponibleException extends RuntimeException {

    public static final String MESSAGE_PAR_DEFAUT =
            "Le catalogue des formations est momentanément indisponible. Veuillez réessayer plus tard.";

    public CatalogueIndisponibleException(Throwable cause) {
        super(MESSAGE_PAR_DEFAUT, cause);
    }

    public CatalogueIndisponibleException(String message) {
        super(message);
    }
}
