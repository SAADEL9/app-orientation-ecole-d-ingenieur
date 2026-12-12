package com.micro.service.catalogservice.service;

import com.micro.service.catalogservice.dto.ComparaisonEcolesResponse;
import com.micro.service.catalogservice.dto.ComparaisonFilieresResponse;
import com.micro.service.catalogservice.entity.EcoleIngenieur;
import com.micro.service.catalogservice.entity.Filiere;
import com.micro.service.catalogservice.exception.ComparaisonInvalideException;
import com.micro.service.catalogservice.exception.RessourceIntrouvableException;
import com.micro.service.catalogservice.mapper.EcoleMapper;
import com.micro.service.catalogservice.mapper.FiliereMapper;
import com.micro.service.catalogservice.repository.EcoleRepository;
import com.micro.service.catalogservice.repository.FiliereRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Comparaison RF10 : de 2 à 3 identifiants distincts, ordre demandé conservé.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ComparaisonService {

    public static final int TAILLE_MIN = 2;
    public static final int TAILLE_MAX = 3;

    private final EcoleRepository ecoleRepository;
    private final FiliereRepository filiereRepository;

    public ComparaisonEcolesResponse comparerEcoles(List<Long> ids) {
        List<Long> identifiants = validerIdentifiants(ids);
        Map<Long, EcoleIngenieur> ecolesParId = ecoleRepository.findWithFilieresByIdIn(identifiants).stream()
                .collect(Collectors.toMap(EcoleIngenieur::getId, Function.identity()));
        verifierPresence(identifiants, ecolesParId.keySet(), "Écoles");
        return new ComparaisonEcolesResponse(identifiants.stream()
                .map(id -> EcoleMapper.toDetail(ecolesParId.get(id)))
                .toList());
    }

    public ComparaisonFilieresResponse comparerFilieres(List<Long> ids) {
        List<Long> identifiants = validerIdentifiants(ids);
        Map<Long, Filiere> filieresParId = filiereRepository.findWithEcoleByIdIn(identifiants).stream()
                .collect(Collectors.toMap(Filiere::getId, Function.identity()));
        verifierPresence(identifiants, filieresParId.keySet(), "Filières");
        return new ComparaisonFilieresResponse(identifiants.stream()
                .map(id -> FiliereMapper.toDetail(filieresParId.get(id)))
                .toList());
    }

    private List<Long> validerIdentifiants(List<Long> ids) {
        if (ids == null || ids.size() < TAILLE_MIN || ids.size() > TAILLE_MAX) {
            throw new ComparaisonInvalideException(
                    "La comparaison exige " + TAILLE_MIN + " ou " + TAILLE_MAX + " identifiants"
            );
        }
        if (ids.stream().anyMatch(Objects::isNull)) {
            throw new ComparaisonInvalideException("Les identifiants de comparaison ne peuvent pas être vides");
        }
        List<Long> identifiants = ids.stream().distinct().toList();
        if (identifiants.size() != ids.size()) {
            throw new ComparaisonInvalideException("Les identifiants de comparaison doivent être distincts");
        }
        return identifiants;
    }

    private void verifierPresence(List<Long> demandes, Set<Long> trouves, String libelle) {
        List<Long> absents = demandes.stream()
                .filter(id -> !trouves.contains(id))
                .toList();
        if (!absents.isEmpty()) {
            String liste = absents.stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(", "));
            throw new RessourceIntrouvableException(libelle + " introuvables : " + liste);
        }
    }
}
