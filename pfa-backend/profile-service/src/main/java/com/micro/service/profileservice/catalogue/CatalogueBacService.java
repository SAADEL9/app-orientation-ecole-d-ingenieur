package com.micro.service.profileservice.catalogue;

import com.micro.service.profileservice.dto.FiliereBacDto;
import com.micro.service.profileservice.dto.MatiereBacDto;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Catalogue centralisé des filières et matières du Bac marocain.
 *
 * <p>Les données proviennent de {@code application.yml} (clé
 * {@code catalogue-bac}) : elles sont configurables sans recompilation et ne
 * sont pas dupliquées dans le frontend.</p>
 */
@Service
public class CatalogueBacService {

    private final Map<String, FiliereBacDto> filieres;

    public CatalogueBacService(CatalogueBacProperties properties) {
        if (properties == null || properties.filieres() == null || properties.filieres().isEmpty()) {
            throw new IllegalStateException("Le catalogue du Bac ne contient aucune filière");
        }

        Map<String, FiliereBacDto> parCode = new LinkedHashMap<>();
        for (CatalogueBacProperties.FiliereProperties filiere : properties.filieres()) {
            if (estVide(filiere.code()) || estVide(filiere.nom()) || filiere.niveau() == null) {
                throw new IllegalStateException("Filière du catalogue incomplète : " + filiere.code());
            }
            if (filiere.matieres() == null || filiere.matieres().isEmpty()) {
                throw new IllegalStateException("La filière " + filiere.code() + " n'a aucune matière");
            }

            Set<String> codesMatieres = new LinkedHashSet<>();
            List<MatiereBacDto> matieres = filiere.matieres().stream()
                    .map(matiere -> {
                        if (estVide(matiere.code()) || estVide(matiere.nom())
                                || matiere.categorie() == null || matiere.evaluation() == null
                                || matiere.coefficient() == null
                                || matiere.coefficient().compareTo(BigDecimal.ZERO) <= 0) {
                            throw new IllegalStateException("Matière du catalogue invalide : " + matiere.code());
                        }
                        if (!codesMatieres.add(matiere.code())) {
                            throw new IllegalStateException("Matière dupliquée " + matiere.code()
                                    + " dans la filière " + filiere.code());
                        }
                        return new MatiereBacDto(
                                matiere.code(),
                                matiere.nom(),
                                matiere.categorie(),
                                matiere.evaluation(),
                                matiere.coefficient()
                        );
                    })
                    .toList();

            FiliereBacDto dto = new FiliereBacDto(
                    filiere.code(), filiere.nom(), filiere.niveau(), matieres);
            if (parCode.putIfAbsent(filiere.code(), dto) != null) {
                throw new IllegalStateException("Filière dupliquée dans le catalogue : " + filiere.code());
            }
        }
        this.filieres = Collections.unmodifiableMap(parCode);
    }

    public List<FiliereBacDto> filieres(NiveauBac niveau) {
        return filieres.values().stream()
                .filter(filiere -> niveau == null || filiere.niveau() == niveau)
                .toList();
    }

    public Optional<FiliereBacDto> trouverFiliere(String code) {
        return Optional.ofNullable(filieres.get(code));
    }

    public Optional<MatiereBacDto> trouverMatiere(String filiereCode, String matiereCode) {
        return trouverFiliere(filiereCode)
                .flatMap(filiere -> filiere.matieres().stream()
                        .filter(matiere -> matiere.code().equals(matiereCode))
                        .findFirst());
    }

    private static boolean estVide(String valeur) {
        return valeur == null || valeur.isBlank();
    }
}
