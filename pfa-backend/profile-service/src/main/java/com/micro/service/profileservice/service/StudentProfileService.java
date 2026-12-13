package com.micro.service.profileservice.service;

import com.micro.service.profileservice.dto.StudentProfileDto;
import com.micro.service.profileservice.dto.StudentProfileRequest;
import com.micro.service.profileservice.entity.StudentProfile;
import com.micro.service.profileservice.mapper.StudentProfileMapper;
import com.micro.service.profileservice.repository.StudentProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudentProfileService {

    private final StudentProfileRepository profilRepository;

    public StudentProfileDto obtenir(UUID utilisateurId) {
        return profilRepository.findById(utilisateurId)
                .map(StudentProfileMapper::toDto)
                .orElseGet(StudentProfileDto::vide);
    }

    @Transactional
    public StudentProfileDto enregistrer(UUID utilisateurId, StudentProfileRequest request) {
        StudentProfile profil = profilRepository.findById(utilisateurId).orElseGet(() -> {
            StudentProfile nouveau = new StudentProfile();
            nouveau.setUtilisateurId(utilisateurId);
            return nouveau;
        });
        profil.setNiveauEtudes(request.niveauEtudes().trim());
        profil.setTypeBacOuDiplome(request.typeBacOuDiplome().trim());
        profil.setMoyenne(request.moyenne());
        profil.setVille(request.ville().trim());
        return StudentProfileMapper.toDto(profilRepository.save(profil));
    }
}
