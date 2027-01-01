package com.micro.service.recommendationservice.repository;

import com.micro.service.recommendationservice.entity.QuestionnaireSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface QuestionnaireSubmissionRepository extends JpaRepository<QuestionnaireSubmission, UUID> {

    /**
     * Dernière soumission d'un compte : la plus récente par date, puis par
     * identifiant en cas d'égalité (déterminisme).
     */
    Optional<QuestionnaireSubmission> findFirstByUserIdOrderBySubmittedAtDescIdDesc(UUID userId);

    long countBySubmittedAtGreaterThanEqual(Instant seuil);

    /** Nombre de comptes distincts ayant soumis au moins un questionnaire. */
    @Query("select count(distinct q.userId) from QuestionnaireSubmission q")
    long countDistinctUtilisateurs();

    /** Date de la dernière soumission toutes comptes confondus (vide si aucune). */
    @Query("select max(q.submittedAt) from QuestionnaireSubmission q")
    Optional<Instant> findDerniereSoumission();
}
