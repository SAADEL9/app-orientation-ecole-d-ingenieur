package com.micro.service.catalogservice.controller;

import com.micro.service.catalogservice.dto.CritereAdmissionDto;
import com.micro.service.catalogservice.dto.EcoleResume;
import com.micro.service.catalogservice.dto.FiliereDetail;
import com.micro.service.catalogservice.dto.FiliereResume;
import com.micro.service.catalogservice.dto.FormationDto;
import com.micro.service.catalogservice.entity.StatutEcole;
import com.micro.service.catalogservice.exception.RessourceIntrouvableException;
import com.micro.service.catalogservice.service.FiliereService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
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
class FiliereControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FiliereService filiereService;

    @Test
    void lister_sansParametres_utiliseLaPaginationEtLeTriParDefaut() throws Exception {
        when(filiereService.lister(any(Pageable.class))).thenReturn(pageFilieres());

        mockMvc.perform(get("/catalog/filieres"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].nom").value("Génie informatique"))
                .andExpect(jsonPath("$.content[0].ecole.nom").value("EMSI"))
                .andExpect(jsonPath("$.totalElements").value(1));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(filiereService).lister(captor.capture());
        Pageable pageable = captor.getValue();
        assertThat(pageable.getPageNumber()).isZero();
        assertThat(pageable.getPageSize()).isEqualTo(20);
        assertThat(pageable.getSort().getOrderFor("nom").getDirection()).isEqualTo(Sort.Direction.ASC);
    }

    @Test
    void lister_parametresPersonnalises_transmetLaPaginationEtLeTri() throws Exception {
        when(filiereService.lister(any(Pageable.class))).thenReturn(pageFilieres());

        mockMvc.perform(get("/catalog/filieres")
                        .param("page", "2")
                        .param("size", "10")
                        .param("sort", "nom,desc"))
                .andExpect(status().isOk());

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(filiereService).lister(captor.capture());
        Pageable pageable = captor.getValue();
        assertThat(pageable.getPageNumber()).isEqualTo(2);
        assertThat(pageable.getPageSize()).isEqualTo(10);
        assertThat(pageable.getSort().getOrderFor("nom").getDirection()).isEqualTo(Sort.Direction.DESC);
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

    private static Page<FiliereResume> pageFilieres() {
        EcoleResume ecole = new EcoleResume(1L, "EMSI", StatutEcole.PRIVE, "Casablanca", "Concours", 45000);
        FiliereResume filiere = new FiliereResume(10L, "Génie informatique", ecole);
        return new PageImpl<>(List.of(filiere), PageRequest.of(0, 20), 1);
    }

    private static FiliereDetail filiereDetail() {
        EcoleResume ecole = new EcoleResume(1L, "EMSI", StatutEcole.PRIVE, "Casablanca", "Concours", 45000);
        CritereAdmissionDto critere = new CritereAdmissionDto(14.0, List.of("Mathématiques"));
        FormationDto formation = new FormationDto(
                100L, "Cycle ingénieur", "Cycle ingénieur", 5, "Formation d'ingénieur", critere
        );
        return new FiliereDetail(10L, "Génie informatique", ecole, List.of(formation));
    }
}
