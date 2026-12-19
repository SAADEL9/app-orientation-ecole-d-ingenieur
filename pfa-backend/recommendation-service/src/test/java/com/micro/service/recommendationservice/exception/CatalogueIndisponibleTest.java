package com.micro.service.recommendationservice.exception;

import com.micro.service.recommendationservice.client.CatalogueClient;
import com.micro.service.recommendationservice.client.ProfilClient;
import com.micro.service.recommendationservice.client.dto.FiliereReferenceDto;
import com.micro.service.recommendationservice.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CatalogueIndisponibleTest.SondeCatalogueController.class)
@Import({SecurityConfig.class, CatalogueIndisponibleTest.SondeCatalogueController.class})
class CatalogueIndisponibleTest {

    private static final UUID ETUDIANT = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CatalogueClient catalogueClient;

    @MockitoBean
    private ProfilClient profilClient;

    @Test
    void catalogueIndisponible_renvoie503AvecLeCodeMetier() throws Exception {
        when(catalogueClient.filieresReference())
                .thenThrow(new CatalogueIndisponibleException(new IOException("connexion refusée")));

        mockMvc.perform(get("/test/catalogue")
                        .with(jwt().jwt(jeton -> jeton.subject(ETUDIANT.toString()))))
                .andExpect(status().isServiceUnavailable())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("CATALOGUE_INDISPONIBLE"))
                .andExpect(jsonPath("$.title").value("Catalogue indisponible"))
                .andExpect(jsonPath("$.detail").value(CatalogueIndisponibleException.MESSAGE_PAR_DEFAUT));
    }

    @RestController
    @RequestMapping("/test")
    public static class SondeCatalogueController {

        private final CatalogueClient catalogueClient;

        SondeCatalogueController(CatalogueClient catalogueClient) {
            this.catalogueClient = catalogueClient;
        }

        @GetMapping("/catalogue")
        List<FiliereReferenceDto> catalogue() {
            return catalogueClient.filieresReference();
        }
    }
}
