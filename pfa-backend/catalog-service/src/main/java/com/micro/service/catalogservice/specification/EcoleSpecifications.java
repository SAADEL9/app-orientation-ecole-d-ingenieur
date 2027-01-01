package com.micro.service.catalogservice.specification;

import com.micro.service.catalogservice.entity.EcoleIngenieur;
import com.micro.service.catalogservice.entity.StatutEcole;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

/**
 * Un {@link Specification} par filtre RF7, à composer en ET dans le service.
 */
public final class EcoleSpecifications {

    private EcoleSpecifications() {
    }

    public static Specification<EcoleIngenieur> avecStatut(StatutEcole statut) {
        return (root, query, builder) -> builder.equal(root.get("statut"), statut);
    }

    public static Specification<EcoleIngenieur> avecVille(String ville) {
        return (root, query, builder) -> builder.equal(
                builder.lower(root.<String>get("ville")),
                ville.toLowerCase(Locale.ROOT)
        );
    }

    public static Specification<EcoleIngenieur> avecNom(String nom) {
        return (root, query, builder) -> builder.like(
                builder.lower(root.<String>get("nom")),
                "%" + nom.toLowerCase(Locale.ROOT) + "%"
        );
    }

    public static Specification<EcoleIngenieur> avecFiliere(String filiere) {
        return (root, query, builder) -> {
            query.distinct(true);
            var filieres = root.join("filieres");
            return builder.like(
                    builder.lower(filieres.<String>get("nom")),
                    "%" + filiere.toLowerCase(Locale.ROOT) + "%"
            );
        };
    }

    public static Specification<EcoleIngenieur> avecNiveau(String niveau) {
        return (root, query, builder) -> {
            query.distinct(true);
            var formations = root.join("filieres").join("formations");
            return builder.equal(
                    builder.lower(formations.<String>get("niveau")),
                    niveau.toLowerCase(Locale.ROOT)
            );
        };
    }

    public static Specification<EcoleIngenieur> avecFraisMax(Integer fraisMax) {
        return (root, query, builder) -> builder.lessThanOrEqualTo(
                root.<Integer>get("fraisScolaire"),
                fraisMax
        );
    }
}
