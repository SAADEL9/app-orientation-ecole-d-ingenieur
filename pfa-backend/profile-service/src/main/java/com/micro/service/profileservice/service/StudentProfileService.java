package com.micro.service.profileservice.service;

import com.micro.service.profileservice.dto.StudentProfileDto;
import com.micro.service.profileservice.dto.StudentProfileRequest;
import com.micro.service.profileservice.entity.StudentProfile;
import com.micro.service.profileservice.mapper.StudentProfileMapper;
import com.micro.service.profileservice.repository.StudentProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudentProfileService {

    private static final String NIVEAU_ETUDES_FIXE = "Bac";

    private final StudentProfileRepository profilRepository;
    private final ReleveNotesService releveNotesService;

    public StudentProfileDto obtenir(UUID utilisateurId) {
        BigDecimal moyenne = releveNotesService.moyenneGlobale(utilisateurId);
        return profilRepository.findById(utilisateurId)
                .map(profil -> StudentProfileMapper.toDto(profil, moyenne))
                .orElseGet(StudentProfileDto::vide);
    }

    @Transactional
    public StudentProfileDto enregistrer(UUID utilisateurId, StudentProfileRequest request) {
        StudentProfile profil = profilRepository.findById(utilisateurId).orElseGet(() -> {
            StudentProfile nouveau = new StudentProfile();
            nouveau.setUtilisateurId(utilisateurId);
            return nouveau;
        });
        profil.setNiveauEtudes(NIVEAU_ETUDES_FIXE);
        profil.setTypeBacOuDiplome(request.typeBacOuDiplome().trim());
        profil.setVille(request.ville().trim());
        profil.setAnneeBac(request.anneeBac());
        profil.setMentionBac(normaliser(request.mentionBac()));
        profil.setMoyenneBac(request.moyenneBac());
        profil.setMoyenneExamenRegional(request.moyenneExamenRegional());
        profil.setMoyenneExamenNational(request.moyenneExamenNational());
        StudentProfile enregistre = profilRepository.save(profil);
        return StudentProfileMapper.toDto(enregistre, releveNotesService.moyenneGlobale(utilisateurId));
    }

    private static String normaliser(String valeur) {
        return valeur == null || valeur.isBlank() ? null : valeur.trim();
    }
}
