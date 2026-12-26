package com.micro.service.catalogservice.repository;

import com.micro.service.catalogservice.entity.DomaineFiliere;
import com.micro.service.catalogservice.entity.Filiere;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.lang.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface FiliereRepository extends JpaRepository<Filiere, Long>, JpaSpecificationExecutor<Filiere> {

    /**
     * Charge une filière avec son école en une seule requête (fiche détaillée).
     */
    @EntityGraph(attributePaths = "ecole")
    Optional<Filiere> findWithEcoleById(Long id);

    /**
     * Charge plusieurs filières avec leur école (comparaison RF10).
     */
    @EntityGraph(attributePaths = "ecole")
    List<Filiere> findWithEcoleByIdIn(Collection<Long> ids);

    /**
     * Référentiel complet, trié par identifiant, pour le moteur de
     * recommandation. L'école, les formations et leurs critères sont chargés
     * en une requête ; les domaines (collection) sont chargés par lots grâce à
     * {@code hibernate.default_batch_fetch_size}. Ne pas joindre deux
     * collections dans le même graphe : le produit cartésien dupliquerait les
     * formations.
     */
    @EntityGraph(attributePaths = {"ecole", "formations", "formations.critere"})
    List<Filiere> findAllByOrderByIdAsc();

    /**
     * Liste paginée : l'école est chargée avec la filière pour éviter le N+1.
     */
    @Override
    @EntityGraph(attributePaths = "ecole")
    Page<Filiere> findAll(Pageable pageable);

    /**
     * Liste paginée filtrée : même stratégie de chargement de l'école.
     */
    @Override
    @EntityGraph(attributePaths = "ecole")
    Page<Filiere> findAll(@Nullable Specification<Filiere> specification, Pageable pageable);

    /** Nombre de filières par domaine, trié par effectif décroissant puis domaine croissant. */
    @Query("""
            select d as domaine, count(f) as filieres
            from Filiere f join f.domaines d
            group by d
            order by count(f) desc, d asc
            """)
    List<RepartitionDomaine> compterParDomaine();

    interface RepartitionDomaine {
        DomaineFiliere getDomaine();

        long getFilieres();
    }
}
