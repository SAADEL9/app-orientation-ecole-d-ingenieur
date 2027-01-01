package com.micro.service.catalogservice.controller;

import com.micro.service.catalogservice.config.SecurityConfig;
import com.micro.service.catalogservice.dto.CatalogueFilter;
import com.micro.service.catalogservice.dto.ComparaisonFilieresResponse;
import com.micro.service.catalogservice.dto.CritereAdmissionDto;
import com.micro.service.catalogservice.dto.EcoleResume;
import com.micro.service.catalogservice.dto.FiliereDetail;
import com.micro.service.catalogservice.dto.FiliereResume;
import com.micro.service.catalogservice.dto.FormationDto;
import com.micro.service.catalogservice.entity.DomaineFiliere;
import com.micro.service.catalogservice.entity.StatutEcole;
import com.micro.service.catalogservice.exception.ComparaisonInvalideException;
import com.micro.service.catalogservice.exception.RessourceIntrouvableException;
import com.micro.service.catalogservice.service.ComparaisonService;
import com.micro.service.catalogservice.service.FiliereService;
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

@WebMvcTest(FiliereController.class)
@Import(SecurityConfig.class)
class FiliereControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FiliereService filiereService;

    @MockitoBean
    private ComparaisonService comparaisonService;

    @Test
    void lister_sansParametres_utiliseLaPaginationEtLeTriParDefaut() throws Exception {
        when(filiereService.lister(any(CatalogueFilter.class), any(Pageable.class))).thenReturn(pageFilieres());

        mockMvc.perform(get("/catalog/filieres"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].nom").value("Génie informatique"))
                .andExpect(jsonPath("$.content[0].ecole.nom").value("EMSI"))
                .andExpect(jsonPath("$.totalElements").value(1));

        Pageable pageable = capturerPageable();
        assertThat(pageable.getPageNumber()).isZero();
        assertThat(pageable.getPageSize()).isEqualTo(20);
        assertThat(pageable.getSort().getOrderFor("nom").getDirection()).isEqualTo(Sort.Direction.ASC);
    }

    @Test
    void lister_parametresPersonnalises_transmetLaPaginationEtLeTri() throws Exception {
        when(filiereService.lister(any(CatalogueFilter.class), any(Pageable.class))).thenReturn(pageFilieres());

        mockMvc.perform(get("/catalog/filieres")
                        .param("page", "2")
                        .param("size", "10")
                        .param("sort", "nom,desc"))
                .andExpect(status().isOk());

        Pageable pageable = capturerPageable();
        assertThat(pageable.getPageNumber()).isEqualTo(2);
        assertThat(pageable.getPageSize()).isEqualTo(10);
        assertThat(pageable.getSort().getOrderFor("nom").getDirection()).isEqualTo(Sort.Direction.DESC);
    }

    @Test
    void lister_filtresTransmis_construitLeCatalogueFilter() throws Exception {
        when(filiereService.lister(any(CatalogueFilter.class), any(Pageable.class))).thenReturn(pageFilieres());

        mockMvc.perform(get("/catalog/filieres")
                        .param("statut", "prive")
                        .param("ville", "Casablanca")
                        .param("nom", "  informatique  ")
                        .param("filiere", "informatique")
                        .param("fraisMax", "45000")
                        .param("niveau", "Cycle ingénieur"))
                .andExpect(status().isOk());

        CatalogueFilter filtre = capturerFiltre();
        assertThat(filtre.statut()).isEqualTo(StatutEcole.PRIVE);
        assertThat(filtre.ville()).isEqualTo("Casablanca");
        assertThat(filtre.nom()).isEqualTo("informatique");
        assertThat(filtre.filiere()).isEqualTo("informatique");
        assertThat(filtre.fraisMax()).isEqualTo(45000);
        assertThat(filtre.niveau()).isEqualTo("Cycle ingénieur");
    }

    @Test
    void lister_statutInvalide_retourne400() throws Exception {
        mockMvc.perform(get("/catalog/filieres").param("statut", "BIDON"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Paramètre invalide"))
                .andExpect(jsonPath("$.detail", containsString("PUBLIC")));

        verifyNoInteractions(filiereService);
    }

    @Test
    void lister_triNonAutorise_retourne400() throws Exception {
        mockMvc.perform(get("/catalog/filieres").param("sort", "ville,asc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Paramètre invalide"))
                .andExpect(jsonPath("$.detail", containsString("ville")));

        verifyNoInteractions(filiereService);
    }

    @Test
    void obtenir_filiereExistante_retourneLaFicheDetaillee() throws Exception {
        when(filiereService.obtenir(10L)).thenReturn(filiereDetail());

        mockMvc.perform(get("/catalog/filieres/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Génie informatique"))
                .andExpect(jsonPath("$.ecole.nom").value("EMSI"))
                .andExpect(jsonPath("$.formations[0].nom").value("Cycle ingénieur"))
                .andExpect(jsonPath("$.formations[0].critere.moyenneMin").value(14.0));
    }

    @Test
    void obtenir_filiereInconnue_retourne404() throws Exception {
        when(filiereService.obtenir(99L))
                .thenThrow(new RessourceIntrouvableException("Filière 99 introuvable"));

        mockMvc.perform(get("/catalog/filieres/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Ressource introuvable"))
                .andExpect(jsonPath("$.detail").value("Filière 99 introuvable"));
    }

    @Test
    void comparer_deuxIdentifiants_retourneLesFilieresDansLOrdreDemande() throws Exception {
        when(comparaisonService.comparerFilieres(List.of(2L, 1L))).thenReturn(
                new ComparaisonFilieresResponse(List.of(
                        filiereDetail(2L, "Génie civil"),
                        filiereDetail(1L, "Génie informatique")
                ))
        );

        mockMvc.perform(get("/catalog/filieres/comparaison").param("ids", "2,1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.filieres[0].nom").value("Génie civil"))
                .andExpect(jsonPath("$.filieres[1].nom").value("Génie informatique"));

        verify(comparaisonService).comparerFilieres(List.of(2L, 1L));
    }

    @Test
    void comparer_quatreIdentifiants_retourne400() throws Exception {
        when(comparaisonService.comparerFilieres(List.of(1L, 2L, 3L, 4L)))
                .thenThrow(new ComparaisonInvalideException("La comparaison exige 2 ou 3 identifiants"));

        mockMvc.perform(get("/catalog/filieres/comparaison").param("ids", "1,2,3,4"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Comparaison invalide"))
                .andExpect(jsonPath("$.detail", containsString("2 ou 3")));
    }

    @Test
    void comparer_identifiantInconnu_retourne404() throws Exception {
        when(comparaisonService.comparerFilieres(List.of(1L, 9L)))
                .thenThrow(new RessourceIntrouvableException("Filières introuvables : 9"));

        mockMvc.perform(get("/catalog/filieres/comparaison").param("ids", "1,9"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Ressource introuvable"))
                .andExpect(jsonPath("$.detail").value("Filières introuvables : 9"));
    }

    @Test
    void reference_retourneToutesLesFilieresAvecDomainesFormationsEtAlternance() throws Exception {
        when(filiereService.listerReference()).thenReturn(List.of(
                filiereDetail(10L, "Génie informatique"),
                filiereDetail(11L, "Génie civil")
        ));

        mockMvc.perform(get("/catalog/filieres/reference"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].nom").value("Génie informatique"))
                .andExpect(jsonPath("$[0].ecole.nom").value("EMSI"))
                .andExpect(jsonPath("$[0].domaines[0]").value("dev"))
                .andExpect(jsonPath("$[0].domaines[1]").value("data"))
                .andExpect(jsonPath("$[0].formations[0].nom").value("Cycle ingénieur"))
                .andExpect(jsonPath("$[0].formations[0].critere.moyenneMin").value(14.0))
                .andExpect(jsonPath("$[0].formations[0].alternance").value(true))
                .andExpect(jsonPath("$[1].id").value(11));
    }

    private Pageable capturerPageable() {
        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(filiereService).lister(any(CatalogueFilter.class), captor.capture());
        return captor.getValue();
    }

    private CatalogueFilter capturerFiltre() {
        ArgumentCaptor<CatalogueFilter> captor = ArgumentCaptor.forClass(CatalogueFilter.class);
        verify(filiereService).lister(captor.capture(), any(Pageable.class));
        return captor.getValue();
    }

    private static Page<FiliereResume> pageFilieres() {
        EcoleResume ecole = new EcoleResume(1L, "EMSI", StatutEcole.PRIVE, "Casablanca", "Concours", 45000);
        FiliereResume filiere = new FiliereResume(10L, "Génie informatique", ecole,
                List.of(DomaineFiliere.DEV, DomaineFiliere.DATA));
        return new PageImpl<>(List.of(filiere), PageRequest.of(0, 20), 1);
    }

    private static FiliereDetail filiereDetail() {
        return filiereDetail(10L, "Génie informatique");
    }

    private static FiliereDetail filiereDetail(Long id, String nom) {
        EcoleResume ecole = new EcoleResume(1L, "EMSI", StatutEcole.PRIVE, "Casablanca", "Concours", 45000);
        CritereAdmissionDto critere = new CritereAdmissionDto(14.0, List.of("Mathématiques"));
        FormationDto formation = new FormationDto(
                100L, "Cycle ingénieur", "Cycle ingénieur", 5, "Formation d'ingénieur", critere, true
        );
        return new FiliereDetail(id, nom, ecole, List.of(DomaineFiliere.DEV, DomaineFiliere.DATA), List.of(formation));
    }
}
