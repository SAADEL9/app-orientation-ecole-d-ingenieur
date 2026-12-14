package com.micro.service.profileservice.service;

import com.micro.service.profileservice.catalogue.CatalogueBacService;
import com.micro.service.profileservice.catalogue.CategorieMatiere;
import com.micro.service.profileservice.catalogue.NiveauBac;
import com.micro.service.profileservice.dto.FiliereBacDto;
import com.micro.service.profileservice.dto.MatiereBacDto;
import com.micro.service.profileservice.dto.MatiereForteDto;
import com.micro.service.profileservice.dto.MoyenneCategorieDto;
import com.micro.service.profileservice.dto.NoteMatiereRequest;
import com.micro.service.profileservice.dto.ReleveNotesDto;
import com.micro.service.profileservice.dto.ReleveNotesRequest;
import com.micro.service.profileservice.dto.ResumeAcademiqueDto;
import com.micro.service.profileservice.entity.NoteMatiere;
import com.micro.service.profileservice.entity.ReleveNotes;
import com.micro.service.profileservice.mapper.ReleveNotesMapper;
import com.micro.service.profileservice.repository.ReleveNotesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReleveNotesService {

    private static final BigDecimal NOTE_MAX_DEFAUT = BigDecimal.valueOf(20);

    private final ReleveNotesRepository releveRepository;
    private final CatalogueBacService catalogueService;

    public List<ReleveNotesDto> lister(UUID utilisateurId) {
        return releveRepository.findByUtilisateurIdOrderByAnneeScolaireAsc(utilisateurId).stream()
                .map(ReleveNotesMapper::toDto)
                .toList();
    }

    @Transactional
    public ReleveNotesDto enregistrer(UUID utilisateurId, ReleveNotesRequest request) {
        String anneeScolaire = request.anneeScolaire().trim();
        FiliereBacDto filiere = validerFiliere(request.filiereCode(), anneeScolaire);
        ReleveNotes releve = releveRepository
                .findByUtilisateurIdAndAnneeScolaireIgnoreCase(utilisateurId, anneeScolaire)
                .orElseGet(() -> {
                    ReleveNotes nouveau = new ReleveNotes();
                    nouveau.setUtilisateurId(utilisateurId);
                    return nouveau;
                });

        releve.setAnneeScolaire(anneeScolaire);
        releve.setFiliereCode(filiere == null ? null : filiere.code());
        releve.getNotes().clear();
        Set<String> cles = new HashSet<>();
        for (NoteMatiereRequest noteRequest : request.notes()) {
            if (noteRequest.note() == null) {
                continue;
            }
            NoteMatiere note = new NoteMatiere();
            appliquerValeurs(note, filiere, noteRequest, cles);
            releve.ajouterNote(note);
        }

        return ReleveNotesMapper.toDto(releveRepository.save(releve));
    }

    @Transactional
    public ReleveNotesDto modifierNote(UUID utilisateurId, UUID releveId, UUID noteId, NoteMatiereRequest request) {
        if (request.note() == null) {
            throw erreur("La note est obligatoire pour modifier une évaluation");
        }
        ReleveNotes releve = charger(utilisateurId, releveId);
        NoteMatiere note = releve.getNotes().stream()
                .filter(candidate -> candidate.getId().equals(noteId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Note introuvable"));
        appliquerValeurs(note, filiereDuReleve(releve), request, cles(releve, note));
        return ReleveNotesMapper.toDto(releveRepository.save(releve));
    }

    @Transactional
    public void supprimerNote(UUID utilisateurId, UUID releveId, UUID noteId) {
        ReleveNotes releve = charger(utilisateurId, releveId);
        boolean retiree = releve.getNotes().removeIf(note -> note.getId().equals(noteId));
        if (!retiree) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Note introuvable");
        }
        releveRepository.save(releve);
    }

    @Transactional
    public void supprimer(UUID utilisateurId, UUID releveId) {
        ReleveNotes releve = charger(utilisateurId, releveId);
        releveRepository.delete(releve);
    }

    /** Moyenne pondérée de toutes les notes, tous relevés confondus. */
    public BigDecimal moyenneGlobale(UUID utilisateurId) {
        return ReleveNotesMapper.moyenne(toutesLesNotes(utilisateurId));
    }

    /**
     * Résumé académique prêt pour le moteur de recommandation : moyennes par
     * catégorie scientifique, meilleures matières et progression entre les deux
     * années du Bac.
     */
    public ResumeAcademiqueDto resume(UUID utilisateurId) {
        List<ReleveNotes> releves = releveRepository.findByUtilisateurIdOrderByAnneeScolaireAsc(utilisateurId);
        List<NoteMatiere> notes = releves.stream()
                .flatMap(releve -> releve.getNotes().stream())
                .toList();

        BigDecimal moyenneGenerale = ReleveNotesMapper.moyenne(notes);
        BigDecimal moyennePremiere = moyenneNiveau(releves, NiveauBac.PREMIERE_BAC);
        BigDecimal moyenneDeuxieme = moyenneNiveau(releves, NiveauBac.DEUXIEME_BAC);
        BigDecimal progression = moyennePremiere == null || moyenneDeuxieme == null
                ? null
                : moyenneDeuxieme.subtract(moyennePremiere);

        Map<CategorieMatiere, List<NoteMatiere>> parCategorie = new LinkedHashMap<>();
        for (NoteMatiere note : notes) {
            if (note.getCategorie() != null && note.getNote() != null) {
                parCategorie.computeIfAbsent(note.getCategorie(), categorie -> new ArrayList<>()).add(note);
            }
        }
        List<MoyenneCategorieDto> moyennesParCategorie = parCategorie.entrySet().stream()
                .map(entree -> new MoyenneCategorieDto(entree.getKey(), ReleveNotesMapper.moyenne(entree.getValue())))
                .toList();

        List<NoteMatiere> meilleuresMatieres = new ArrayList<>(notes.stream()
                .filter(note -> note.getNote() != null)
                .toList());
        meilleuresMatieres.sort((premiere, deuxieme) -> ReleveNotesMapper.noteSur20(deuxieme)
                .compareTo(ReleveNotesMapper.noteSur20(premiere)));
        List<MatiereForteDto> top = meilleuresMatieres.stream()
                .limit(5)
                .map(note -> new MatiereForteDto(
                        note.getMatiereCode(), note.getMatiere(), note.getCategorie(),
                        ReleveNotesMapper.noteSur20(note)))
                .toList();

        return new ResumeAcademiqueDto(
                moyenneGenerale, moyennePremiere, moyenneDeuxieme, progression,
                moyennesParCategorie, top);
    }

    private List<NoteMatiere> toutesLesNotes(UUID utilisateurId) {
        return releveRepository.findByUtilisateurIdOrderByAnneeScolaireAsc(utilisateurId).stream()
                .flatMap(releve -> releve.getNotes().stream())
                .toList();
    }

    private BigDecimal moyenneNiveau(List<ReleveNotes> releves, NiveauBac niveau) {
        return ReleveNotesMapper.moyenne(releves.stream()
                .filter(releve -> NiveauBac.depuisAnneeScolaire(releve.getAnneeScolaire()) == niveau)
                .flatMap(releve -> releve.getNotes().stream())
                .toList());
    }

    private ReleveNotes charger(UUID utilisateurId, UUID releveId) {
        return releveRepository.findByIdAndUtilisateurId(releveId, utilisateurId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Relevé de notes introuvable"));
    }

    private FiliereBacDto filiereDuReleve(ReleveNotes releve) {
        if (releve.getFiliereCode() == null || releve.getFiliereCode().isBlank()) {
            return null;
        }
        return catalogueService.trouverFiliere(releve.getFiliereCode())
                .orElseThrow(() -> erreur("Filière inconnue : " + releve.getFiliereCode()));
    }

    private FiliereBacDto validerFiliere(String filiereCode, String anneeScolaire) {
        if (filiereCode == null || filiereCode.isBlank()) {
            return null;
        }
        FiliereBacDto filiere = catalogueService.trouverFiliere(filiereCode.trim())
                .orElseThrow(() -> erreur("Filière inconnue : " + filiereCode));
        if (NiveauBac.depuisAnneeScolaire(anneeScolaire) != filiere.niveau()) {
            throw erreur("La filière " + filiere.nom() + " ne correspond pas à l'année " + anneeScolaire);
        }
        return filiere;
    }

    /**
     * Applique une note du catalogue (ou une ancienne note libre) et vérifie
     * l'unicité matière + type d'évaluation.
     */
    private void appliquerValeurs(NoteMatiere note, FiliereBacDto filiere,
                                  NoteMatiereRequest request, Set<String> cles) {
        MatiereBacDto matiere = filiere == null ? null : resoudreMatiere(filiere, request);

        note.setMatiereCode(matiere != null ? matiere.code() : videEnNull(request.matiereCode()));
        note.setMatiere(matiere != null ? matiere.nom() : request.matiere().trim());
        note.setNote(request.note());
        note.setNoteMax(request.noteMax() == null ? NOTE_MAX_DEFAUT : request.noteMax());
        note.setCoefficient(request.coefficient() != null
                ? request.coefficient()
                : matiere == null ? 1 : matiere.coefficient().intValue());
        note.setTypeEvaluation(request.typeEvaluation() != null
                ? request.typeEvaluation()
                : matiere == null ? null : matiere.evaluation());
        note.setCategorie(matiere == null ? null : matiere.categorie());

        String cle = cle(note);
        if (!cles.add(cle)) {
            throw erreur("Une note existe déjà pour " + note.getMatiere()
                    + " et ce type d'évaluation");
        }
    }

    private MatiereBacDto resoudreMatiere(FiliereBacDto filiere, NoteMatiereRequest request) {
        if (request.matiereCode() == null || request.matiereCode().isBlank()) {
            throw erreur("Le code de la matière est obligatoire pour la filière " + filiere.nom());
        }
        return catalogueService.trouverMatiere(filiere.code(), request.matiereCode())
                .orElseThrow(() -> erreur("Matière " + request.matiereCode()
                        + " absente de la filière " + filiere.nom()));
    }

    private Set<String> cles(ReleveNotes releve, NoteMatiere exclue) {
        Set<String> cles = new HashSet<>();
        for (NoteMatiere note : releve.getNotes()) {
            if (!note.getId().equals(exclue.getId())) {
                cles.add(cle(note));
            }
        }
        return cles;
    }

    private static String cle(NoteMatiere note) {
        String matiere = note.getMatiereCode() != null && !note.getMatiereCode().isBlank()
                ? note.getMatiereCode()
                : note.getMatiere().toLowerCase();
        String evaluation = note.getTypeEvaluation() == null ? "AUCUNE" : note.getTypeEvaluation().name();
        return matiere + "|" + evaluation;
    }

    private static String videEnNull(String valeur) {
        return valeur == null || valeur.isBlank() ? null : valeur.trim();
    }

    private static ResponseStatusException erreur(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
