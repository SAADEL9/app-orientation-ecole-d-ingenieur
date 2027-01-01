package com.micro.service.catalogservice.repository;

import com.micro.service.catalogservice.entity.Formation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FormationRepository extends JpaRepository<Formation, Long> {

    long countByFiliereId(Long filiereId);

    long countByCritereIsNotNull();
}
