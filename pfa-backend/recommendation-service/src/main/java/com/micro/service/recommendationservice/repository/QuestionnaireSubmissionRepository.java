package com.micro.service.recommendationservice.repository;

import com.micro.service.recommendationservice.entity.QuestionnaireSubmission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface QuestionnaireSubmissionRepository extends JpaRepository<QuestionnaireSubmission, UUID> {
}
