package com.micro.service.catalogservice.repository;

import com.micro.service.catalogservice.entity.EcoleIngenieur;
import com.micro.service.catalogservice.entity.StatutEcole;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface EcoleRepository extends JpaRepository<EcoleIngenieur, Long>, JpaSpecificationExecutor<EcoleIngenieur> {

    /**
     * Charge une école avec ses filières en une seule requête (fiche détaillée).
     */
    @EntityGraph(attributePaths = "filieres")
    Optional<EcoleIngenieur> findWithFilieresById(Long id);

    /**
     * Charge plusieurs écoles avec leurs filières (comparaison RF10).
     */
    @EntityGraph(attributePaths = "filieres")
    List<EcoleIngenieur> findWithFilieresByIdIn(Collection<Long> ids);

    long countByStatut(StatutEcole statut);

    /** Nombre d'écoles par ville, trié par effectif décroissant puis ville croissante. */
    @Query("""
            select e.ville as ville, count(e) as ecoles
            from EcoleIngenieur e
            group by e.ville
            order by count(e) desc, e.ville asc
            """)
    List<RepartitionVille> compterParVille();

    interface RepartitionVille {
        String getVille();

        long getEcoles();
    }
}
