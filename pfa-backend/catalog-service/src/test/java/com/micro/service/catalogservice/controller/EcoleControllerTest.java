package com.micro.service.catalogservice.controller;

import com.micro.service.catalogservice.config.SecurityConfig;
import com.micro.service.catalogservice.dto.CatalogueFilter;
import com.micro.service.catalogservice.dto.ComparaisonEcolesResponse;
import com.micro.service.catalogservice.dto.CritereAdmissionDto;
import com.micro.service.catalogservice.dto.EcoleDetail;
import com.micro.service.catalogservice.dto.EcoleResume;
import com.micro.service.catalogservice.dto.FiliereAvecFormations;
import com.micro.service.catalogservice.dto.FormationDto;
import com.micro.service.catalogservice.entity.DomaineFiliere;
import com.micro.service.catalogservice.entity.StatutEcole;
import com.micro.service.catalogservice.exception.ComparaisonInvalideException;
import com.micro.service.catalogservice.exception.RessourceIntrouvableException;
import com.micro.service.catalogservice.service.ComparaisonService;
import com.micro.service.catalogservice.service.EcoleService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EcoleController.class)
@Import(SecurityConfig.class)
class EcoleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EcoleService ecoleService;

    @MockitoBean
    private ComparaisonService comparaisonService;

    @Test
    void lister_sansParametres_utiliseLaPaginationEtLeTriParDefaut() throws Exception {
        when(ecoleService.lister(any(CatalogueFilter.class), any(Pageable.class))).thenReturn(pageEcoles());

        mockMvc.perform(get("/catalog/ecoles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].nom").value("EMSI"))
                .andExpect(jsonPath("$.content[0].statut").value("PRIVE"))
                .andExpect(jsonPath("$.totalElements").value(1));

        Pageable pageable = capturerPageable();
        assertThat(pageable.getPageNumber()).isZero();
        assertThat(pageable.getPageSize()).isEqualTo(20);
        assertThat(pageable.getSort().getOrderFor("nom").getDirection()).isEqualTo(Sort.Direction.ASC);

        CatalogueFilter filtre = capturerFiltre();
        assertThat(filtre.statut()).isNull();
        assertThat(filtre.ville()).isNull();
        assertThat(filtre.filiere()).isNull();
        assertThat(filtre.fraisMax()).isNull();
        assertThat(filtre.niveau()).isNull();
    }

    @Test
    void lister_parametresPersonnalises_transmetLaPaginationEtLeTri() throws Exception {
        when(ecoleService.lister(any(CatalogueFilter.class), any(Pageable.class))).thenReturn(pageEcoles());

        mockMvc.perform(get("/catalog/ecoles")
                        .param("page", "1")
                        .param("size", "5")
                        .param("sort", "ville,desc"))
                .andExpect(status().isOk());

        Pageable pageable = capturerPageable();
        assertThat(pageable.getPageNumber()).isEqualTo(1);
        assertThat(pageable.getPageSize()).isEqualTo(5);
        assertThat(pageable.getSort().getOrderFor("ville").getDirection()).isEqualTo(Sort.Direction.DESC);
    }

    @Test
    void lister_filtresTransmis_construitLeCatalogueFilter() throws Exception {
        when(ecoleService.lister(any(CatalogueFilter.class), any(Pageable.class))).thenReturn(pageEcoles());

        mockMvc.perform(get("/catalog/ecoles")
                        .param("statut", "public")
                        .param("ville", "  Casablanca  ")
                        .param("nom", "  EMSI  ")
                        .param("filiere", "  informatique  ")
                        .param("fraisMax", "45000")
                        .param("niveau", "  Cycle ingénieur  "))
                .andExpect(status().isOk());

        CatalogueFilter filtre = capturerFiltre();
        assertThat(filtre.statut()).isEqualTo(StatutEcole.PUBLIC);
        assertThat(filtre.ville()).isEqualTo("Casablanca");
        assertThat(filtre.nom()).isEqualTo("EMSI");
        assertThat(filtre.filiere()).isEqualTo("informatique");
        assertThat(filtre.fraisMax()).isEqualTo(45000);
        assertThat(filtre.niveau()).isEqualTo("Cycle ingénieur");
    }

    @Test
    void lister_statutInvalide_retourne400() throws Exception {
        mockMvc.perform(get("/catalog/ecoles").param("statut", "BIDON"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Paramètre invalide"))
                .andExpect(jsonPath("$.detail", containsString("PUBLIC")));

        verifyNoInteractions(ecoleService);
    }

    @Test
    void lister_fraisMaxNegatif_retourne400() throws Exception {
        mockMvc.perform(get("/catalog/ecoles").param("fraisMax", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Paramètre invalide"));

        verifyNoInteractions(ecoleService);
    }

    @Test
    void lister_triNonAutorise_retourne400() throws Exception {
        mockMvc.perform(get("/catalog/ecoles").param("sort", "statut,asc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Paramètre invalide"))
                .andExpect(jsonPath("$.detail", containsString("statut")));

        verifyNoInteractions(ecoleService);
    }

    @Test
    void lister_tailleSuperieureAMaximum_retourne400() throws Exception {
        mockMvc.perform(get("/catalog/ecoles").param("size", "200"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Paramètre invalide"));

        verifyNoInteractions(ecoleService);
    }

    @Test
    void obtenir_ecoleExistante_retourneLaFicheDetaillee() throws Exception {
        when(ecoleService.obtenir(1L)).thenReturn(ecoleDetail());

        mockMvc.perform(get("/catalog/ecoles/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("EMSI"))
                .andExpect(jsonPath("$.filieres[0].nom").value("Génie informatique"))
                .andExpect(jsonPath("$.filieres[0].formations[0].niveau").value("Cycle ingénieur"))
                .andExpect(jsonPath("$.filieres[0].formations[0].critere.moyenneMin").value(13.5))
                .andExpect(jsonPath("$.filieres[0].formations[0].critere.matieresCle[0]").value("Mathématiques"));
    }

    @Test
    void obtenir_ecoleInconnue_retourne404() throws Exception {
        when(ecoleService.obtenir(99L))
                .thenThrow(new RessourceIntrouvableException("École 99 introuvable"));

        mockMvc.perform(get("/catalog/ecoles/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Ressource introuvable"))
                .andExpect(jsonPath("$.detail").value("École 99 introuvable"));
    }

    @Test
    void comparer_deuxIdentifiants_retourneLesEcolesDansLOrdreDemande() throws Exception {
        when(comparaisonService.comparerEcoles(List.of(1L, 2L))).thenReturn(
                new ComparaisonEcolesResponse(List.of(
                        ecoleDetail(1L, "EMSI"),
                        ecoleDetail(2L, "ENSA")
                ))
        );

        mockMvc.perform(get("/catalog/ecoles/comparaison").param("ids", "1,2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ecoles[0].nom").value("EMSI"))
                .andExpect(jsonPath("$.ecoles[1].nom").value("ENSA"));

        verify(comparaisonService).comparerEcoles(List.of(1L, 2L));
    }

    @Test
    void comparer_unSeulIdentifiant_retourne400() throws Exception {
        when(comparaisonService.comparerEcoles(List.of(1L)))
                .thenThrow(new ComparaisonInvalideException("La comparaison exige 2 ou 3 identifiants"));

        mockMvc.perform(get("/catalog/ecoles/comparaison").param("ids", "1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Comparaison invalide"))
                .andExpect(jsonPath("$.detail", containsString("2 ou 3")));
    }

    @Test
    void comparer_identifiantInconnu_retourne404() throws Exception {
        when(comparaisonService.comparerEcoles(List.of(1L, 9L)))
                .thenThrow(new RessourceIntrouvableException("Écoles introuvables : 9"));

        mockMvc.perform(get("/catalog/ecoles/comparaison").param("ids", "1,9"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Ressource introuvable"))
                .andExpect(jsonPath("$.detail").value("Écoles introuvables : 9"));
    }

    private Pageable capturerPageable() {
        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(ecoleService).lister(any(CatalogueFilter.class), captor.capture());
        return captor.getValue();
    }

    private CatalogueFilter capturerFiltre() {
        ArgumentCaptor<CatalogueFilter> captor = ArgumentCaptor.forClass(CatalogueFilter.class);
        verify(ecoleService).lister(captor.capture(), any(Pageable.class));
        return captor.getValue();
    }

    private static Page<EcoleResume> pageEcoles() {
        EcoleResume ecole = new EcoleResume(1L, "EMSI", StatutEcole.PRIVE, "Casablanca", "Concours", 45000);
        return new PageImpl<>(List.of(ecole), PageRequest.of(0, 20), 1);
    }

    private static EcoleDetail ecoleDetail() {
        return ecoleDetail(1L, "EMSI");
    }

    private static EcoleDetail ecoleDetail(Long id, String nom) {
        CritereAdmissionDto critere = new CritereAdmissionDto(13.5, List.of("Mathématiques", "Physique"));
        FormationDto formation = new FormationDto(
                100L, "Cycle ingénieur", "Cycle ingénieur", 5, "Formation d'ingénieur", critere, false
        );
        FiliereAvecFormations filiere = new FiliereAvecFormations(
                10L, "Génie informatique", List.of(DomaineFiliere.DEV), List.of(formation)
        );
        return new EcoleDetail(
                id, nom, StatutEcole.PRIVE, "Casablanca", "Concours", 45000, List.of(filiere)
        );
    }
}
