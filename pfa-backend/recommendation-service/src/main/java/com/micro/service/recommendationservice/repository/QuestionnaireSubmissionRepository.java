package com.micro.service.recommendationservice.repository;

import com.micro.service.recommendationservice.entity.QuestionnaireSubmission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface QuestionnaireSubmissionRepository extends JpaRepository<QuestionnaireSubmission, UUID> {

    /**
     * Dernière soumission d'un compte : la plus récente par date, puis par
     * identifiant en cas d'égalité (déterminisme).
     */
    Optional<QuestionnaireSubmission> findFirstByUserIdOrderBySubmittedAtDescIdDesc(UUID userId);
}
