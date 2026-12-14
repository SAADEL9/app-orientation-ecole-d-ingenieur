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

    @Mock
    private ReleveNotesService releveNotesService;

    @InjectMocks
    private StudentProfileService profilService;

    private final UUID utilisateurId = UUID.randomUUID();

    @Test
    void retourneUnProfilVideQuandAucuneLigneExiste() {
        when(profilRepository.findById(utilisateurId)).thenReturn(Optional.empty());

        StudentProfileDto profil = profilService.obtenir(utilisateurId);

        assertThat(profil.complet()).isFalse();
        assertThat(profil.niveauEtudes()).isEqualTo("Bac");
        assertThat(profil.moyenne()).isNull();
    }

    @Test
    void retourneLeProfilExistantAvecLaMoyenneDesReleves() {
        StudentProfile entite = profil("Bac+2", "Bac sciences maths", "Rabat");
        when(profilRepository.findById(utilisateurId)).thenReturn(Optional.of(entite));
        when(releveNotesService.moyenneGlobale(utilisateurId)).thenReturn(new BigDecimal("16.25"));

        StudentProfileDto profil = profilService.obtenir(utilisateurId);

        assertThat(profil.complet()).isTrue();
        assertThat(profil.niveauEtudes()).isEqualTo("Bac");
        assertThat(profil.moyenne()).isEqualByComparingTo("16.25");
        assertThat(profil.ville()).isEqualTo("Rabat");
        assertThat(profil.anneeBac()).isEqualTo(2024);
        assertThat(profil.mentionBac()).isEqualTo("Très bien");
        assertThat(profil.moyenneBac()).isEqualByComparingTo("16.50");
        assertThat(profil.moyenneExamenRegional()).isEqualByComparingTo("15.75");
        assertThat(profil.moyenneExamenNational()).isEqualByComparingTo("17.25");
    }

    @Test
    void creeLeProfilEtNettoieLesEspaces() {
        when(profilRepository.findById(utilisateurId)).thenReturn(Optional.empty());
        when(profilRepository.save(any(StudentProfile.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(releveNotesService.moyenneGlobale(utilisateurId)).thenReturn(null);

        StudentProfileDto profil = profilService.enregistrer(utilisateurId,
                new StudentProfileRequest("  Bac+2 ", " Bac sciences maths ", " Rabat ",
                        2024, " Très bien ", new BigDecimal("16.50"),
                        new BigDecimal("15.75"), new BigDecimal("17.25")));

        ArgumentCaptor<StudentProfile> captor = ArgumentCaptor.forClass(StudentProfile.class);
        verify(profilRepository).save(captor.capture());
        StudentProfile enregistre = captor.getValue();
        assertThat(enregistre.getUtilisateurId()).isEqualTo(utilisateurId);
        assertThat(enregistre.getNiveauEtudes()).isEqualTo("Bac");
        assertThat(enregistre.getTypeBacOuDiplome()).isEqualTo("Bac sciences maths");
        assertThat(enregistre.getVille()).isEqualTo("Rabat");
        assertThat(enregistre.getAnneeBac()).isEqualTo(2024);
        assertThat(enregistre.getMentionBac()).isEqualTo("Très bien");
        assertThat(enregistre.getMoyenneBac()).isEqualByComparingTo("16.50");
        assertThat(enregistre.getMoyenneExamenRegional()).isEqualByComparingTo("15.75");
        assertThat(enregistre.getMoyenneExamenNational()).isEqualByComparingTo("17.25");
        assertThat(profil.complet()).isTrue();
        assertThat(profil.moyenne()).isNull();
    }

    @Test
    void metAJourLeProfilExistantSansChangerLIdentifiant() {
        StudentProfile existant = profil("Bac", "Bac SVT", "Fès");
        when(profilRepository.findById(utilisateurId)).thenReturn(Optional.of(existant));
        when(profilRepository.save(existant)).thenReturn(existant);
        when(releveNotesService.moyenneGlobale(utilisateurId)).thenReturn(new BigDecimal("14.75"));

        StudentProfileDto profil = profilService.enregistrer(utilisateurId,
                new StudentProfileRequest("Bac+1", "Licence", "Casablanca",
                        2025, "  Bien  ", new BigDecimal("14.00"), null, null));

        assertThat(existant.getUtilisateurId()).isEqualTo(utilisateurId);
        assertThat(existant.getNiveauEtudes()).isEqualTo("Bac");
        assertThat(existant.getTypeBacOuDiplome()).isEqualTo("Licence");
        assertThat(existant.getVille()).isEqualTo("Casablanca");
        assertThat(existant.getAnneeBac()).isEqualTo(2025);
        assertThat(existant.getMentionBac()).isEqualTo("Bien");
        assertThat(existant.getMoyenneBac()).isEqualByComparingTo("14.00");
        assertThat(existant.getMoyenneExamenRegional()).isNull();
        assertThat(existant.getMoyenneExamenNational()).isNull();
        assertThat(profil.complet()).isTrue();
        assertThat(profil.moyenne()).isEqualByComparingTo("14.75");
    }

    private StudentProfile profil(String niveau, String diplome, String ville) {
        StudentProfile profil = new StudentProfile();
        profil.setUtilisateurId(utilisateurId);
        profil.setNiveauEtudes(niveau);
        profil.setTypeBacOuDiplome(diplome);
        profil.setVille(ville);
        profil.setAnneeBac(2024);
        profil.setMentionBac("Très bien");
        profil.setMoyenneBac(new BigDecimal("16.50"));
        profil.setMoyenneExamenRegional(new BigDecimal("15.75"));
        profil.setMoyenneExamenNational(new BigDecimal("17.25"));
        profil.setModifieLe(Instant.parse("2026-12-13T10:00:00Z"));
        return profil;
    }
}
