package com.micro.service.catalogservice.specification;

import com.micro.service.catalogservice.entity.Filiere;
import com.micro.service.catalogservice.entity.StatutEcole;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

/**
 * Un {@link Specification} par filtre RF7, à composer en ET dans le service.
 */
public final class FiliereSpecifications {

    private FiliereSpecifications() {
    }

    public static Specification<Filiere> avecStatut(StatutEcole statut) {
        return (root, query, builder) -> builder.equal(
                root.join("ecole").get("statut"),
                statut
        );
    }

    public static Specification<Filiere> avecVille(String ville) {
        return (root, query, builder) -> builder.equal(
                builder.lower(root.join("ecole").<String>get("ville")),
                ville.toLowerCase(Locale.ROOT)
        );
    }

    public static Specification<Filiere> avecNom(String nom) {
        return (root, query, builder) -> builder.like(
                builder.lower(root.<String>get("nom")),
                "%" + nom.toLowerCase(Locale.ROOT) + "%"
        );
    }

    public static Specification<Filiere> avecFiliere(String filiere) {
        return (root, query, builder) -> builder.like(
                builder.lower(root.<String>get("nom")),
                "%" + filiere.toLowerCase(Locale.ROOT) + "%"
        );
    }

    public static Specification<Filiere> avecFraisMax(Integer fraisMax) {
        return (root, query, builder) -> builder.lessThanOrEqualTo(
                root.join("ecole").<Integer>get("fraisScolaire"),
                fraisMax
        );
    }

    public static Specification<Filiere> avecNiveau(String niveau) {
        return (root, query, builder) -> {
            query.distinct(true);
            var formations = root.join("formations");
            return builder.equal(
                    builder.lower(formations.<String>get("niveau")),
                    niveau.toLowerCase(Locale.ROOT)
            );
        };
    }
}
