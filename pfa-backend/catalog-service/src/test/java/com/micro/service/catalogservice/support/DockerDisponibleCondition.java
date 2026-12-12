package com.micro.service.catalogservice.support;

import org.junit.jupiter.api.extension.ConditionEvaluationResult;
import org.junit.jupiter.api.extension.ExecutionCondition;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.testcontainers.DockerClientFactory;

/**
 * Ignore les tests d'intégration quand aucun démon Docker n'est joignable
 * depuis la JVM de test, avec un message expliquant comment les exécuter.
 */
public class DockerDisponibleCondition implements ExecutionCondition {

    private static final String MESSAGE_INDISPONIBLE =
            "Docker est introuvable depuis la JVM de test : lancez ./mvnw -B verify depuis WSL, "
                    + "ou exposez le démon Docker à Windows (variable DOCKER_HOST).";

    @Override
    public ConditionEvaluationResult evaluateExecutionCondition(ExtensionContext context) {
        if (DockerClientFactory.instance().isDockerAvailable()) {
            return ConditionEvaluationResult.enabled("Docker est disponible");
        }
        return ConditionEvaluationResult.disabled(MESSAGE_INDISPONIBLE);
    }
}
