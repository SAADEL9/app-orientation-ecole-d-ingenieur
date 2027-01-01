package com.micro.service.recommendationservice.repository;

import com.micro.service.recommendationservice.entity.PonderationUtilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PonderationUtilisateurRepository extends JpaRepository<PonderationUtilisateur, UUID> {
}
