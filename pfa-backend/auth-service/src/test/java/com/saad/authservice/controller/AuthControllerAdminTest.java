package com.saad.authservice.controller;

import com.saad.authservice.config.SecurityConfig;
import com.saad.authservice.dto.UserDto;
import com.saad.authservice.entities.Provider;
import com.saad.authservice.entities.Role;
import com.saad.authservice.entities.User;
import com.saad.authservice.exception.AuthExceptionHandler;
import com.saad.authservice.exception.ErreurMetierException;
import com.saad.authservice.repository.UserRepository;
import com.saad.authservice.service.PasswordResetService;
import com.saad.authservice.service.TokenService;
import com.saad.authservice.service.UserAdminService;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import({SecurityConfig.class, AuthExceptionHandler.class})
@TestPropertySource(properties = {
        "app.google-client-id=test.apps.googleusercontent.com",
        "app.refresh-token-days=7",
        "app.cookie-secure=false"
})
class AuthControllerAdminTest {

    private static final UUID ADMIN_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID CIBLE_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final Instant CREATION = Instant.parse("2026-01-02T10:15:30Z");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserRepository users;

    @MockitoBean
    private PasswordEncoder encoder;

    @MockitoBean
    private TokenService tokens;

    @MockitoBean
    private PasswordResetService passwordReset;

    @MockitoBean
    private UserAdminService userAdmin;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private static RequestPostProcessor admin() {
        return jwt()
                .jwt(j -> j.subject(ADMIN_ID.toString()))
                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"));
    }

    private static RequestPostProcessor etudiant() {
        return jwt()
                .jwt(j -> j.subject(CIBLE_ID.toString()))
                .authorities(new SimpleGrantedAuthority("ROLE_STUDENT"));
    }

    private static UserDto dto(UUID id, Role role, boolean actif) {
        return new UserDto(id.toString(), "alice@example.com", "Alice", role.name(),
                actif, "LOCAL", CREATION);
    }

    private static User entite(UUID id, Role role, boolean actif) {
        User u = new User();
        u.setId(id);
        u.setEmail("alice@example.com");
        u.setName("Alice");
        u.setRole(role);
        u.setActif(actif);
        u.setProvider(Provider.LOCAL);
        u.setPasswordHash("hash");
        u.setCreatedAt(CREATION);
        return u;
    }

    @Test
    void lister_sansJeton_renvoie401() throws Exception {
        mockMvc.perform(get("/auth/users"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(userAdmin);
    }

    @Test
    void lister_avecEtudiant_renvoie403() throws Exception {
        mockMvc.perform(get("/auth/users").with(etudiant()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(userAdmin);
    }

    @Test
    void lister_avecAdmin_renvoieLaPageEtLesChampsUtilisateur() throws Exception {
        when(userAdmin.lister(null, null, 0, 20))
                .thenReturn(new PageImpl<>(List.of(dto(CIBLE_ID, Role.STUDENT, true)),
                        PageRequest.of(0, 20), 1));

        mockMvc.perform(get("/auth/users").with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].email").value("alice@example.com"))
                .andExpect(jsonPath("$.content[0].role").value("STUDENT"))
                .andExpect(jsonPath("$.content[0].actif").value(true))
                .andExpect(jsonPath("$.content[0].provider").value("LOCAL"))
                .andExpect(jsonPath("$.content[0].createdAt").exists())
                .andExpect(jsonPath("$.content[0].passwordHash").doesNotExist());
    }

    @Test
    void lister_transmetRechercheRoleEtPagination() throws Exception {
        when(userAdmin.lister("alice", "ADMIN", 1, 10))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(1, 10), 0));

        mockMvc.perform(get("/auth/users").with(admin())
                        .param("recherche", "alice")
                        .param("role", "ADMIN")
                        .param("page", "1")
                        .param("size", "10"))
                .andExpect(status().isOk());

        verify(userAdmin).lister("alice", "ADMIN", 1, 10);
    }

    @Test
    void lister_roleInconnu_renvoie400_PARAMETRE_INVALIDE() throws Exception {
        when(userAdmin.lister(null, "BIDON", 0, 20))
                .thenThrow(new ErreurMetierException(HttpStatus.BAD_REQUEST, "PARAMETRE_INVALIDE",
                        "Rôle inconnu : BIDON."));

        mockMvc.perform(get("/auth/users").with(admin()).param("role", "BIDON"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PARAMETRE_INVALIDE"));
    }

    @Test
    void lister_paginationInvalide_renvoie400_PARAMETRE_INVALIDE() throws Exception {
        when(userAdmin.lister(null, null, -1, 20))
                .thenThrow(new ErreurMetierException(HttpStatus.BAD_REQUEST, "PARAMETRE_INVALIDE",
                        "Le numéro de page doit être supérieur ou égal à 0."));

        mockMvc.perform(get("/auth/users").with(admin()).param("page", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PARAMETRE_INVALIDE"));
    }

    @Test
    void detail_avecAdmin_renvoieLeDto() throws Exception {
        when(userAdmin.detail(CIBLE_ID)).thenReturn(dto(CIBLE_ID, Role.STUDENT, true));

        mockMvc.perform(get("/auth/users/{id}", CIBLE_ID).with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(CIBLE_ID.toString()))
                .andExpect(jsonPath("$.name").value("Alice"))
                .andExpect(jsonPath("$.actif").value(true));
    }

    @Test
    void detail_inconnu_renvoie404_RESSOURCE_INTROUVABLE() throws Exception {
        when(userAdmin.detail(CIBLE_ID)).thenThrow(new ErreurMetierException(
                HttpStatus.NOT_FOUND, "RESSOURCE_INTROUVABLE", "Utilisateur introuvable."));

        mockMvc.perform(get("/auth/users/{id}", CIBLE_ID).with(admin()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESSOURCE_INTROUVABLE"));
    }

    @Test
    void detail_identifiantInvalide_renvoie400_IDENTIFIANT_INVALIDE() throws Exception {
        mockMvc.perform(get("/auth/users/pas-un-uuid").with(admin()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("IDENTIFIANT_INVALIDE"));

        verifyNoInteractions(userAdmin);
    }

    @Test
    void changerRole_avecAdmin_renvoieLeDtoMisAJour() throws Exception {
        when(userAdmin.changerRole(CIBLE_ID, Role.ADMIN, ADMIN_ID))
                .thenReturn(dto(CIBLE_ID, Role.ADMIN, true));

        mockMvc.perform(patch("/auth/users/{id}/role", CIBLE_ID).with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"ADMIN\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"));

        verify(userAdmin).changerRole(CIBLE_ID, Role.ADMIN, ADMIN_ID);
    }

    @Test
    void changerRole_roleManquant_renvoie400_CORPS_INVALIDE() throws Exception {
        mockMvc.perform(patch("/auth/users/{id}/role", CIBLE_ID).with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("CORPS_INVALIDE"))
                .andExpect(jsonPath("$.champs.role").exists());

        verifyNoInteractions(userAdmin);
    }

    @Test
    void changerRole_roleInconnu_renvoie400_CORPS_INVALIDE() throws Exception {
        mockMvc.perform(patch("/auth/users/{id}/role", CIBLE_ID).with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"BIDON\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("CORPS_INVALIDE"));

        verifyNoInteractions(userAdmin);
    }

    @Test
    void changerRole_avecEtudiant_renvoie403() throws Exception {
        mockMvc.perform(patch("/auth/users/{id}/role", CIBLE_ID).with(etudiant())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"ADMIN\"}"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(userAdmin);
    }

    @Test
    void changerRole_autoModification_renvoie400_AUTO_MODIFICATION_INTERDITE() throws Exception {
        when(userAdmin.changerRole(ADMIN_ID, Role.STUDENT, ADMIN_ID))
                .thenThrow(new ErreurMetierException(HttpStatus.BAD_REQUEST,
                        "AUTO_MODIFICATION_INTERDITE", "Vous ne pouvez pas retirer votre propre rôle administrateur."));

        mockMvc.perform(patch("/auth/users/{id}/role", ADMIN_ID).with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"STUDENT\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("AUTO_MODIFICATION_INTERDITE"));
    }

    @Test
    void changerStatut_avecAdmin_renvoieLeDtoMisAJour() throws Exception {
        when(userAdmin.changerStatut(CIBLE_ID, false, ADMIN_ID))
                .thenReturn(dto(CIBLE_ID, Role.STUDENT, false));

        mockMvc.perform(patch("/auth/users/{id}/statut", CIBLE_ID).with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"actif\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.actif").value(false));

        verify(userAdmin).changerStatut(CIBLE_ID, false, ADMIN_ID);
    }

    @Test
    void changerStatut_actifManquant_renvoie400_CORPS_INVALIDE() throws Exception {
        mockMvc.perform(patch("/auth/users/{id}/statut", CIBLE_ID).with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("CORPS_INVALIDE"))
                .andExpect(jsonPath("$.champs.actif").exists());

        verifyNoInteractions(userAdmin);
    }

    @Test
    void changerStatut_dernierAdminActif_renvoie400_DERNIER_ADMIN_ACTIF() throws Exception {
        when(userAdmin.changerStatut(CIBLE_ID, false, ADMIN_ID))
                .thenThrow(new ErreurMetierException(HttpStatus.BAD_REQUEST, "DERNIER_ADMIN_ACTIF",
                        "Impossible de désactiver le dernier administrateur actif."));

        mockMvc.perform(patch("/auth/users/{id}/statut", CIBLE_ID).with(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"actif\":false}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("DERNIER_ADMIN_ACTIF"));
    }

    @Test
    void changerStatut_avecEtudiant_renvoie403() throws Exception {
        mockMvc.perform(patch("/auth/users/{id}/statut", CIBLE_ID).with(etudiant())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"actif\":false}"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(userAdmin);
    }

    @Test
    void login_compteDesactive_renvoie403_COMPTE_DESACTIVE() throws Exception {
        User inactif = entite(CIBLE_ID, Role.STUDENT, false);
        when(users.findByEmail("alice@example.com")).thenReturn(Optional.of(inactif));
        when(encoder.matches("Password123!", "hash")).thenReturn(true);
        doThrow(new ErreurMetierException(HttpStatus.FORBIDDEN, "COMPTE_DESACTIVE",
                "Ce compte est désactivé. Contactez un administrateur."))
                .when(userAdmin).verifierActif(inactif);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"alice@example.com\",\"password\":\"Password123!\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("COMPTE_DESACTIVE"));

        verifyNoInteractions(tokens);
    }

    @Test
    void login_mauvaisMotDePasseSurCompteDesactive_renvoie401SansRevelerLeStatut() throws Exception {
        User inactif = entite(CIBLE_ID, Role.STUDENT, false);
        when(users.findByEmail("alice@example.com")).thenReturn(Optional.of(inactif));
        when(encoder.matches("Mauvais123!", "hash")).thenReturn(false);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"alice@example.com\",\"password\":\"Mauvais123!\"}"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(userAdmin, tokens);
    }

    @Test
    void refresh_compteDesactive_renvoie403_COMPTE_DESACTIVE() throws Exception {
        User inactif = entite(CIBLE_ID, Role.STUDENT, false);
        when(tokens.consume("raw-token")).thenReturn(inactif);
        doThrow(new ErreurMetierException(HttpStatus.FORBIDDEN, "COMPTE_DESACTIVE",
                "Ce compte est désactivé. Contactez un administrateur."))
                .when(userAdmin).verifierActif(inactif);

        mockMvc.perform(post("/auth/refresh").cookie(new Cookie("refresh_token", "raw-token")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("COMPTE_DESACTIVE"));

        verify(tokens).consume("raw-token");
    }

    @Test
    void me_renvoieLesChampsEtendusSansMotDePasse() throws Exception {
        when(users.findById(ADMIN_ID)).thenReturn(Optional.of(entite(ADMIN_ID, Role.ADMIN, true)));

        mockMvc.perform(get("/auth/me").with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.actif").value(true))
                .andExpect(jsonPath("$.provider").value("LOCAL"))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

}
