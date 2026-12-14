package com.micro.service.profileservice.repository;

import com.micro.service.profileservice.entity.ReleveNotes;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReleveNotesRepository extends JpaRepository<ReleveNotes, UUID> {

    @EntityGraph(attributePaths = "notes")
    List<ReleveNotes> findByUtilisateurIdOrderByAnneeScolaireAsc(UUID utilisateurId);

    @EntityGraph(attributePaths = "notes")
    Optional<ReleveNotes> findByUtilisateurIdAndAnneeScolaireIgnoreCase(UUID utilisateurId, String anneeScolaire);

    Optional<ReleveNotes> findByIdAndUtilisateurId(UUID id, UUID utilisateurId);
}
