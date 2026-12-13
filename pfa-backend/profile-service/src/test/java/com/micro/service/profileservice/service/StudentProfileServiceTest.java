package com.micro.service.profileservice.service;

import com.micro.service.profileservice.dto.StudentProfileDto;
import com.micro.service.profileservice.dto.StudentProfileRequest;
import com.micro.service.profileservice.entity.StudentProfile;
import com.micro.service.profileservice.repository.StudentProfileRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentProfileServiceTest {

    @Mock
    private StudentProfileRepository profilRepository;

    @InjectMocks
    private StudentProfileService profilService;

    private final UUID utilisateurId = UUID.randomUUID();

    @Test
    void retourneUnProfilVideQuandAucuneLigneExiste() {
        when(profilRepository.findById(utilisateurId)).thenReturn(Optional.empty());

        StudentProfileDto profil = profilService.obtenir(utilisateurId);

        assertThat(profil.complet()).isFalse();
        assertThat(profil.niveauEtudes()).isNull();
        assertThat(profil.moyenne()).isNull();
    }

    @Test
    void retourneLeProfilExistant() {
        StudentProfile entite = profil("Bac+2", "Bac sciences maths", "16.25", "Rabat");
        when(profilRepository.findById(utilisateurId)).thenReturn(Optional.of(entite));

        StudentProfileDto profil = profilService.obtenir(utilisateurId);

        assertThat(profil.complet()).isTrue();
        assertThat(profil.niveauEtudes()).isEqualTo("Bac+2");
        assertThat(profil.moyenne()).isEqualByComparingTo("16.25");
        assertThat(profil.ville()).isEqualTo("Rabat");
    }

    @Test
    void creeLeProfilEtNettoieLesEspaces() {
        when(profilRepository.findById(utilisateurId)).thenReturn(Optional.empty());
        when(profilRepository.save(any(StudentProfile.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StudentProfileDto profil = profilService.enregistrer(utilisateurId,
                new StudentProfileRequest("  Bac+2 ", " Bac sciences maths ", new BigDecimal("15.50"), " Rabat "));

        ArgumentCaptor<StudentProfile> captor = ArgumentCaptor.forClass(StudentProfile.class);
        verify(profilRepository).save(captor.capture());
        StudentProfile enregistre = captor.getValue();
        assertThat(enregistre.getUtilisateurId()).isEqualTo(utilisateurId);
        assertThat(enregistre.getNiveauEtudes()).isEqualTo("Bac+2");
        assertThat(enregistre.getTypeBacOuDiplome()).isEqualTo("Bac sciences maths");
        assertThat(enregistre.getVille()).isEqualTo("Rabat");
        assertThat(profil.complet()).isTrue();
    }

    @Test
    void metAJourLeProfilExistantSansChangerLIdentifiant() {
        StudentProfile existant = profil("Bac", "Bac SVT", "12.00", "Fès");
        when(profilRepository.findById(utilisateurId)).thenReturn(Optional.of(existant));
        when(profilRepository.save(existant)).thenReturn(existant);

        StudentProfileDto profil = profilService.enregistrer(utilisateurId,
                new StudentProfileRequest("Bac+1", "Licence", new BigDecimal("14.75"), "Casablanca"));

        assertThat(existant.getUtilisateurId()).isEqualTo(utilisateurId);
        assertThat(existant.getNiveauEtudes()).isEqualTo("Bac+1");
        assertThat(existant.getTypeBacOuDiplome()).isEqualTo("Licence");
        assertThat(existant.getMoyenne()).isEqualByComparingTo("14.75");
        assertThat(existant.getVille()).isEqualTo("Casablanca");
        assertThat(profil.complet()).isTrue();
    }

    private StudentProfile profil(String niveau, String diplome, String moyenne, String ville) {
        StudentProfile profil = new StudentProfile();
        profil.setUtilisateurId(utilisateurId);
        profil.setNiveauEtudes(niveau);
        profil.setTypeBacOuDiplome(diplome);
        profil.setMoyenne(new BigDecimal(moyenne));
        profil.setVille(ville);
        profil.setModifieLe(Instant.parse("2026-12-13T10:00:00Z"));
        return profil;
    }
}
